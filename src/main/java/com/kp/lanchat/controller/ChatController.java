package com.kp.lanchat.controller;

import com.kp.lanchat.dto.chat.ChatResponse;
import com.kp.lanchat.dto.chat.CreateChatRequest;
import com.kp.lanchat.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chats")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ChatResponse create(@RequestBody @Valid CreateChatRequest request, Authentication authentication) {
        return chatService.createChat(request, authentication.getName());
    }

    @GetMapping
    public List<ChatResponse> myChats(Authentication authentication) {
        return chatService.getMyChats(authentication.getName());
    }

    @GetMapping("/{chatId}/members")
    public List<com.kp.lanchat.dto.chat.ChatMemberInfoResponse> members(@PathVariable Long chatId,
                                                                      Authentication authentication) {
        return chatService.getChatMembers(chatId, authentication.getName());
    }
}
