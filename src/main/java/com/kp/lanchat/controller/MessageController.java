package com.kp.lanchat.controller;

import com.kp.lanchat.dto.message.MessageRequest;
import com.kp.lanchat.dto.message.MessageResponse;
import com.kp.lanchat.entity.enums.MessageStatus;
import com.kp.lanchat.service.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Контроллер для работы с сообщениями.
 * Содержит REST-эндпоинты для отправки, редактирования, удаления сообщений,
 * получения истории, поиска, фильтрации по периоду, изменения статуса,
 * пометки как прочитанных, загрузки вложений и экспорта в текстовый файл.
 */
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    /** Сервис для работы с сообщениями. */
    private final MessageService messageService;

    /**
     * Отправляет текстовое сообщение в чат.
     * @param chatId ID чата
     * @param request тело сообщения (контент)
     * @param auth объект авторизации текущего пользователя
     * @return DTO отправленного сообщения
     */
    @PostMapping("/chat/{chatId}")
    public MessageResponse send(@PathVariable Long chatId, @RequestBody @Valid MessageRequest request, Authentication auth) {
        return messageService.send(chatId, request, auth.getName());
    }

    /**
     * Редактирует существующее сообщение по ID.
     * @param messageId ID сообщения
     * @param request новое содержимое сообщения
     * @param auth текущий пользователь (используется для проверки прав)
     */
    @PutMapping("/{messageId}")
    public MessageResponse edit(@PathVariable Long messageId, @RequestBody @Valid MessageRequest request, Authentication auth) {
        return messageService.edit(messageId, request, auth.getName());
    }

    /**
     * Удаляет сообщение (логическое/физическое удаление реализуется в сервисе).
     */
    @DeleteMapping("/{messageId}")
    public void delete(@PathVariable Long messageId, Authentication auth) {
        messageService.delete(messageId, auth.getName());
    }

    /**
     * Возвращает историю сообщений для чата.
     * @param chatId ID чата
     */
    @GetMapping("/chat/{chatId}")
    public List<MessageResponse> history(@PathVariable Long chatId) {
        return messageService.history(chatId);
    }

    /**
     * Ищет сообщения в чате по ключевому слову.
     * @param chatId ID чата
     * @param keyword строка для поиска внутри текста сообщений
     */
    @GetMapping("/chat/{chatId}/search")
    public List<MessageResponse> search(@PathVariable Long chatId, @RequestParam String keyword) {
        return messageService.search(chatId, keyword);
    }

    /**
     * Фильтрует сообщения чата по временному промежутку.
     * @param from начало периода (включительно)
     * @param to конец периода (включительно)
     */
    @GetMapping("/chat/{chatId}/filter")
    public List<MessageResponse> filter(@PathVariable Long chatId,
                                        @RequestParam LocalDateTime from,
                                        @RequestParam LocalDateTime to) {
        return messageService.filterByPeriod(chatId, from, to);
    }

    /**
     * Обновляет статус сообщения (например: SENT, DELIVERED, READ).
     * Используется patch-запрос для частичного обновления.
     */
    @PatchMapping("/{messageId}/status")
    public void status(@PathVariable Long messageId, @RequestParam MessageStatus status, Authentication auth) {
        messageService.updateStatus(messageId, status, auth.getName());
    }

    /**
     * Помечает все сообщения в чате как прочитанные для текущего пользователя.
     */
    @PostMapping("/chat/{chatId}/read")
    public void markRead(@PathVariable Long chatId, Authentication auth) {
        messageService.markChatAsRead(chatId, auth.getName());
    }

    /**
     * Загружает файл-вложение в чат. Ожидает multipart/form-data с полем `file`.
     * Дополнительно можно передать текстовую часть `content`.
     * @return DTO сообщения с информацией о вложении (url, имя)
     */
    @PostMapping(value = "/chat/{chatId}/attachment", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MessageResponse uploadAttachment(@PathVariable Long chatId,
                                            @RequestParam("file") org.springframework.web.multipart.MultipartFile file,
                                            @RequestParam(value = "content", required = false) String content,
                                            Authentication auth) {
        return messageService.sendAttachment(chatId, file, content, auth.getName());
    }

    /**
     * Экспортирует историю чата в текстовый файл и возвращает как attachment.
     * Формирует Content-Disposition с именем `chat-{chatId}.txt`.
     */
    @GetMapping("/chat/{chatId}/export")
    public ResponseEntity<ByteArrayResource> export(@PathVariable Long chatId) {
        String text = messageService.exportToTxt(chatId);
        ByteArrayResource resource = new ByteArrayResource(text.getBytes(StandardCharsets.UTF_8));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=chat-" + chatId + ".txt")
                .contentType(MediaType.TEXT_PLAIN)
                .contentLength(resource.contentLength())
                .body(resource);
    }
}
