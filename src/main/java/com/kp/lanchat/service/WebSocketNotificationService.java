package com.kp.lanchat.service;

import com.kp.lanchat.dto.message.MessageResponse;
import com.kp.lanchat.dto.message.MessageStatusEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WebSocketNotificationService {
    /** Шаблон для отправки сообщений через STOMP/WebSocket. */
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Широковещательная отправка DTO сообщения в тему конкретного чата.
     * Клиенты, подписанные на `/topic/chat/{chatId}`, получат событие.
     */
    public void broadcastMessage(MessageResponse message) {
        messagingTemplate.convertAndSend("/topic/chat/" + message.getChatId(), message);
    }

    /**
     * Широковещательная отправка события изменения статуса сообщения.
     * Отправляется в тему `/topic/chat/{chatId}/status`.
     */
    public void broadcastStatus(MessageStatusEvent event) {
        messagingTemplate.convertAndSend("/topic/chat/" + event.getChatId() + "/status", event);
    }
}
