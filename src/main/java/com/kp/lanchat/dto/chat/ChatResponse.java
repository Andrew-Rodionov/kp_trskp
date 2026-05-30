package com.kp.lanchat.dto.chat;

import com.kp.lanchat.entity.enums.ChatType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ChatResponse {
    /** ID чата. */
    private Long id;

    /** Тип чата (PRIVATE/ROOM). */
    private ChatType type;

    /** Название чата (для групповых чатов). */
    private String title;

    /** Для приватного чата — имя другого участника. */
    private String counterpartUsername;

    /** Тег/метка другого участника (если есть). */
    private String counterpartTag;

    /** Кто создал чат (username). */
    private String createdByUsername;

    /** Время создания чата. */
    private LocalDateTime createdAt;
}
