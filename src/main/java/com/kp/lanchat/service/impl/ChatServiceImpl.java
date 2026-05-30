package com.kp.lanchat.service.impl;

import com.kp.lanchat.dto.chat.ChatMemberInfoResponse;
import com.kp.lanchat.dto.chat.ChatResponse;
import com.kp.lanchat.dto.chat.CreateChatRequest;
import com.kp.lanchat.entity.Chat;
import com.kp.lanchat.entity.ChatMember;
import com.kp.lanchat.entity.Users;
import com.kp.lanchat.entity.enums.ChatType;
import com.kp.lanchat.repository.ChatMemberRepository;
import com.kp.lanchat.repository.ChatRepository;
import com.kp.lanchat.repository.UsersRepository;
import com.kp.lanchat.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    /**
     * Реализация логики управления чатами: создание, список чатов пользователя,
     * получение информации об участниках.
     */

    private final ChatRepository chatRepository;
    private final ChatMemberRepository chatMemberRepository;
    private final UsersRepository usersRepository;

    @Override
    @Transactional
    public ChatResponse createChat(CreateChatRequest request, String currentUsername) {
        // Создаём приватный или групповой чат, создаём записи Chat и ChatMember
        Users owner = usersRepository.findByUsername(currentUsername).orElseThrow();

        if (request.getType() == ChatType.PRIVATE) {
            if (request.getParticipantIds() == null || request.getParticipantIds().size() != 1) {
                throw new IllegalArgumentException("Private chat requires exactly one participant");
            }
            Long otherId = request.getParticipantIds().get(0);
            Optional<Chat> existing = findExistingPrivateChat(owner.getId(), otherId);
            if (existing.isPresent()) {
                return toDtoForUser(existing.get(), owner);
            }
            Users other = usersRepository.findById(otherId).orElseThrow();
            request.setTitle(other.getUsername());
        }

        if (request.getType() == ChatType.GROUP && (request.getTitle() == null || request.getTitle().isBlank())) {
            throw new IllegalArgumentException("Group chat requires a title");
        }

        Chat chat = new Chat();
        chat.setType(request.getType());
        chat.setTitle(request.getTitle());
        chat.setCreatedBy(owner);
        chat = chatRepository.save(chat);

        List<Long> participantIds = new ArrayList<>();
        participantIds.add(owner.getId());
        if (request.getParticipantIds() != null) {
            participantIds.addAll(request.getParticipantIds());
        }

        Chat finalChat = chat;
        participantIds.stream().distinct().forEach(userId -> {
            Users user = usersRepository.findById(userId).orElseThrow();
            ChatMember member = new ChatMember();
            member.setChat(finalChat);
            member.setUser(user);
            chatMemberRepository.save(member);
        });
        return toDtoForUser(chat, owner);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatResponse> getMyChats(String currentUsername) {
        // Возвращает список чатов, в которых состоит пользователь
        Users me = usersRepository.findByUsername(currentUsername).orElseThrow();
        return chatMemberRepository.findByUser_Id(me.getId())
                .stream()
                .map(ChatMember::getChat)
                .map(chat -> toDtoForUser(chat, me))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatMemberInfoResponse> getChatMembers(Long chatId, String currentUsername) {
        // Возвращает информацию об участниках чата (id, username, avatar, lastKnownIp)
        Users me = usersRepository.findByUsername(currentUsername).orElseThrow();
        if (!chatMemberRepository.existsByChat_IdAndUser_Username(chatId, currentUsername)) {
            throw new IllegalStateException("You are not a member of this chat");
        }
        return chatMemberRepository.findByChat_Id(chatId)
                .stream()
                .map(ChatMember::getUser)
                .map(user -> ChatMemberInfoResponse.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .displayName(user.getDisplayName())
                        .tag(user.getTag())
                        .avatarUrl(user.getAvatarUrl())
                        .lastKnownIp(user.getLastKnownIp())
                        .build())
                .toList();
    }

    private Optional<Chat> findExistingPrivateChat(Long user1Id, Long user2Id) {
        // Ищет существующий приватный чат между двумя пользователями
        return chatMemberRepository.findByUser_Id(user1Id).stream()
                .map(ChatMember::getChat)
                .filter(chat -> chat.getType() == ChatType.PRIVATE)
                .filter(chat -> {
                    List<ChatMember> members = chatMemberRepository.findByChat_Id(chat.getId());
                    return members.size() == 2 && members.stream().anyMatch(m -> m.getUser().getId().equals(user2Id));
                })
                .findFirst();
    }

    private ChatResponse toDtoForUser(Chat chat, Users currentUser) {
        List<ChatMember> members = chatMemberRepository.findByChat_Id(chat.getId());
        Users counterpart = members.stream()
                .map(ChatMember::getUser)
                .filter(u -> !u.getId().equals(currentUser.getId()))
                .findFirst()
                .orElse(null);

        String chatTitle = chat.getTitle();
        if (chat.getType() == ChatType.PRIVATE && counterpart != null) {
            chatTitle = counterpart.getUsername();
        } else if ((chatTitle == null || chatTitle.isBlank()) && chat.getType() == ChatType.GROUP) {
            chatTitle = "Группа #" + chat.getId();
        }

        return ChatResponse.builder()
                .id(chat.getId())
                .type(chat.getType())
                .title(chatTitle)
                .counterpartUsername(counterpart != null ? counterpart.getUsername() : null)
                .counterpartTag(counterpart != null ? counterpart.getTag() : null)
                .createdByUsername(chat.getCreatedBy() != null ? chat.getCreatedBy().getUsername() : null)
                .createdAt(chat.getCreatedAt())
                .build();
    }
}
