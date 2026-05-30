package com.kp.lanchat.service.impl;

import com.kp.lanchat.dto.message.MessageRequest;
import com.kp.lanchat.dto.message.MessageResponse;
import com.kp.lanchat.dto.message.MessageStatusEvent;
import com.kp.lanchat.entity.Chat;
import com.kp.lanchat.entity.Message;
import com.kp.lanchat.entity.Users;
import com.kp.lanchat.entity.enums.MessageStatus;
import com.kp.lanchat.repository.ChatMemberRepository;
import com.kp.lanchat.repository.ChatRepository;
import com.kp.lanchat.repository.MessageRepository;
import com.kp.lanchat.repository.UsersRepository;
import com.kp.lanchat.service.FileStorageService;
import com.kp.lanchat.service.MessageService;
import com.kp.lanchat.service.WebSocketNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    /**
     * Реализация бизнес-логики сообщений: отправка, редактирование, чтение истории,
     * работа со вложениями, экспорт и уведомления через WebSocket.
     */

    private final MessageRepository messageRepository;
    private final ChatRepository chatRepository;
    private final ChatMemberRepository chatMemberRepository;
    private final UsersRepository usersRepository;
    private final FileStorageService fileStorageService;
    private final WebSocketNotificationService notificationService;

    @Override
    @Transactional
    public MessageResponse send(Long chatId, MessageRequest request, String currentUsername) {
        // Проверяем членство и сохраняем сообщение
        ensureMember(chatId, currentUsername);
        Chat chat = chatRepository.findById(chatId).orElseThrow();
        Users sender = usersRepository.findByUsername(currentUsername).orElseThrow();
        Message message = new Message();
        message.setChat(chat);
        message.setSender(sender);
        message.setContent(request.getContent());
        message = messageRepository.save(message);
        MessageResponse dto = toDto(message);
        notificationService.broadcastMessage(dto);
        return dto;
    }

    @Override
    @Transactional
    public MessageResponse sendAttachment(Long chatId, MultipartFile file, String content, String currentUsername) {
        // Обработка загрузки файла: сохраняем файл, создаём запись сообщения и уведомляем
        ensureMember(chatId, currentUsername);
        Chat chat = chatRepository.findById(chatId).orElseThrow();
        Users sender = usersRepository.findByUsername(currentUsername).orElseThrow();
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Attachment file is required");
        }
        try {
            String attachmentUrl = fileStorageService.storeFile(file);
            Message message = new Message();
            message.setChat(chat);
            message.setSender(sender);
            message.setContent(content == null ? "" : content);
            message.setAttachmentUrl(attachmentUrl);
            message.setAttachmentName(file.getOriginalFilename());
            message = messageRepository.save(message);
            MessageResponse dto = toDto(message);
            notificationService.broadcastMessage(dto);
            return dto;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot save attachment", e);
        }
    }

    @Override
    @Transactional
    public MessageResponse edit(Long messageId, MessageRequest request, String currentUsername) {
        // Редактирование текста сообщения и уведомление подписчиков
        Message message = messageRepository.findById(messageId).orElseThrow();
        if (!message.getSender().getUsername().equals(currentUsername)) {
            throw new IllegalStateException("You can edit only your messages");
        }
        message.setContent(request.getContent());
        message.setEditedAt(LocalDateTime.now());
        MessageResponse dto = toDto(messageRepository.save(message));
        notificationService.broadcastMessage(dto);
        return dto;
    }

    @Override
    @Transactional
    public void delete(Long messageId, String currentUsername) {
        // Логическое удаление: помечаем удалённым и заменяем текст
        Message message = messageRepository.findById(messageId).orElseThrow();
        if (!message.getSender().getUsername().equals(currentUsername)) {
            throw new IllegalStateException("You can delete only your messages");
        }
        message.setDeletedAt(LocalDateTime.now());
        message.setContent("Сообщение удалено");
        MessageResponse dto = toDto(messageRepository.save(message));
        notificationService.broadcastMessage(dto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageResponse> history(Long chatId) {
        // Получаем историю сообщений для чата (read-only транзакция)
        return messageRepository.findByChat_IdOrderBySentAtAsc(chatId)
                .stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageResponse> search(Long chatId, String keyword) {
        return messageRepository.findByChat_IdAndContentContainingIgnoreCaseAndDeletedAtIsNullOrderBySentAtAsc(chatId, keyword)
                .stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageResponse> filterByPeriod(Long chatId, LocalDateTime from, LocalDateTime to) {
        return messageRepository.findByChat_IdAndSentAtBetweenAndDeletedAtIsNullOrderBySentAtAsc(chatId, from, to)
                .stream().map(this::toDto).toList();
    }

    @Override
    @Transactional
    public void updateStatus(Long messageId, MessageStatus status, String username) {
        // Обновление статуса конкретного сообщения и широковещательное уведомление
        Message message = messageRepository.findById(messageId).orElseThrow();
        ensureMember(message.getChat().getId(), username);
        message.setStatus(status);
        messageRepository.save(message);
        notificationService.broadcastStatus(new MessageStatusEvent(messageId, message.getChat().getId(), status));
    }

    @Override
    @Transactional
    public void markChatAsRead(Long chatId, String username) {
        // Пометка всех входящих сообщений как прочитанных пользователем
        ensureMember(chatId, username);
        messageRepository.findByChat_IdAndSender_UsernameNotAndDeletedAtIsNull(chatId, username)
                .forEach(message -> {
                    if (message.getStatus() != MessageStatus.READ) {
                        message.setStatus(MessageStatus.READ);
                        messageRepository.save(message);
                        notificationService.broadcastStatus(
                                new MessageStatusEvent(message.getId(), chatId, MessageStatus.READ));
                    }
                });
    }

    @Override
    @Transactional(readOnly = true)
    public String exportToTxt(Long chatId) {
        // Формирование текстовой выгрузки истории чата
        StringBuilder builder = new StringBuilder();
        history(chatId).forEach(m -> {
            builder.append("[")
                    .append(m.getSentAt())
                    .append("] ")
                    .append(m.getSenderUsername())
                    .append(" (")
                    .append(statusLabel(m.getStatus()))
                    .append("): ")
                    .append(m.getContent() != null ? m.getContent() : "")
                    .append(System.lineSeparator());
            if (m.getAttachmentName() != null) {
                builder.append("[Файл] ")
                        .append(m.getAttachmentName())
                        .append(" -> ")
                        .append(m.getAttachmentUrl())
                        .append(System.lineSeparator());
            }
        });
        return builder.toString();
    }

    private void ensureMember(Long chatId, String username) {
        if (!chatMemberRepository.existsByChat_IdAndUser_Username(chatId, username)) {
            throw new IllegalStateException("You are not a member of this chat");
        }
    }

    private String statusLabel(MessageStatus status) {
        return switch (status) {
            case SENT -> "отправлено";
            case DELIVERED -> "доставлено";
            case READ -> "прочитано";
        };
    }

    private MessageResponse toDto(Message message) {
        return MessageResponse.builder()
                .id(message.getId())
                .chatId(message.getChat().getId())
                .senderUsername(message.getSender().getUsername())
                .senderAvatarUrl(message.getSender().getAvatarUrl())
                .content(message.getContent())
                .attachmentUrl(message.getAttachmentUrl())
                .attachmentName(message.getAttachmentName())
                .status(message.getStatus())
                .sentAt(message.getSentAt())
                .editedAt(message.getEditedAt())
                .deleted(message.getDeletedAt() != null)
                .build();
    }
}
