package com.kp.lanchat.dto.message;

import com.kp.lanchat.entity.enums.MessageStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class MessageResponse {
    /** ID сообщения. */
    private Long id;

    /** ID чата, в котором было отправлено сообщение. */
    private Long chatId;

    /** Логин отправителя. */
    private String senderUsername;

    /** URL аватара отправителя. */
    private String senderAvatarUrl;

    /** Текст сообщения. */
    private String content;

    /** URL к файлу-вложению, если есть. */
    private String attachmentUrl;

    /** Оригинальное имя вложенного файла. */
    private String attachmentName;

    /** Текущий статус сообщения (SENT, DELIVERED, READ и т.п.). */
    private MessageStatus status;

    /** Время отправки сообщения. */
    private LocalDateTime sentAt;

    /** Время последнего редактирования сообщения (если было). */
    private LocalDateTime editedAt;

    /** Флаг удаления (логическое удаление). */
    private Boolean deleted;
}
