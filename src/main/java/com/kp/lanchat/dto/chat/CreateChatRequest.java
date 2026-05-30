package com.kp.lanchat.dto.chat;

import com.kp.lanchat.entity.enums.ChatType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateChatRequest {
    /** Тип чата (PRIVATE/ROOM и т.д.) — обязательно. */
    @NotNull
    private ChatType type;

    /** Заголовок/название чата (опционально для групповых чатов). */
    private String title;

    /** Список ID участников при создании групповго чата. */
    private List<Long> participantIds;
}
