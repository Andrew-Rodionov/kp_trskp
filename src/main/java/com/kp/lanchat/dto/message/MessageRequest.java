package com.kp.lanchat.dto.message;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MessageRequest {
    /** Текст сообщения (обязательное поле). */
    @NotBlank
    private String content;
}
