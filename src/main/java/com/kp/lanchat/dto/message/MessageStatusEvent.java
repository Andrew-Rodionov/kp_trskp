package com.kp.lanchat.dto.message;

import com.kp.lanchat.entity.enums.MessageStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MessageStatusEvent {
    /** ID сообщения, статус которого изменился. */
    private Long messageId;

    /** ID чата, к которому относится сообщение. */
    private Long chatId;

    /** Новый статус сообщения. */
    private MessageStatus status;
}
