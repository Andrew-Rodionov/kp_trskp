package com.kp.lanchat.websocket;

import com.kp.lanchat.dto.message.MessageRequest;
import com.kp.lanchat.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import java.security.Principal;

/**
 * WebSocket-контроллер для обработки сообщений чата.
 * Принимает STOMP-сообщения от клиента и передаёт их в MessageService.
 */
@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final MessageService messageService;

    /**
     * Обрабатывает отправку сообщения через WebSocket на адрес `/app/chat/{chatId}/send`.
     */
    @MessageMapping("/chat/{chatId}/send")
    public void send(@DestinationVariable Long chatId, @Payload MessageRequest request, Principal principal) {
        messageService.send(chatId, request, principal.getName());
    }
}
