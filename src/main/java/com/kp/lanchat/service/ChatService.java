package com.kp.lanchat.service;

import com.kp.lanchat.dto.chat.ChatMemberInfoResponse;
import com.kp.lanchat.dto.chat.ChatResponse;
import com.kp.lanchat.dto.chat.CreateChatRequest;

import java.util.List;

/**
 * Сервис для управления чатами: создание, список текущих чатов и получение участников.
 */
public interface ChatService {
    /** Создать чат по данным из DTO. */
    ChatResponse createChat(CreateChatRequest request, String currentUsername);

    /** Получить список чатов, в которых участвует пользователь. */
    List<ChatResponse> getMyChats(String currentUsername);

    /** Получить информацию об участниках конкретного чата. */
    List<ChatMemberInfoResponse> getChatMembers(Long chatId, String currentUsername);
}
