package com.kp.lanchat.service;

import com.kp.lanchat.dto.message.MessageRequest;
import com.kp.lanchat.dto.message.MessageResponse;
import com.kp.lanchat.entity.enums.MessageStatus;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервис для работы с сообщениями — бизнес-логика отправки/редактирования/чтения.
 * Методы реализуют операции, используемые контроллерами и WebSocket-слоем.
 */
public interface MessageService {
    /** Отправить текстовое сообщение в чат. */
    MessageResponse send(Long chatId, MessageRequest request, String currentUsername);

    /** Отправить файл-вложение в чат с опциональным текстом. */
    MessageResponse sendAttachment(Long chatId, MultipartFile file, String content, String currentUsername);

    /** Редактировать существующее сообщение (проверяет права отправителя). */
    MessageResponse edit(Long messageId, MessageRequest request, String currentUsername);

    /** Удалить сообщение (логика удаления в реализации). */
    void delete(Long messageId, String currentUsername);

    /** Получить историю сообщений чата. */
    List<MessageResponse> history(Long chatId);

    /** Найти сообщения по ключевому слову в чате. */
    List<MessageResponse> search(Long chatId, String keyword);

    /** Отфильтровать сообщения по временному интервалу. */
    List<MessageResponse> filterByPeriod(Long chatId, LocalDateTime from, LocalDateTime to);

    /** Обновить статус отдельного сообщения (SENT/DELIVERED/READ). */
    void updateStatus(Long messageId, MessageStatus status, String username);

    /** Пометить все сообщения в чате как прочитанные для пользователя. */
    void markChatAsRead(Long chatId, String username);

    /** Экспорт истории чата в текстовый формат (возвращает готовый текст). */
    String exportToTxt(Long chatId);
}
