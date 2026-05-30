package com.kp.lanchat.entity;

import com.kp.lanchat.entity.enums.MessageStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "message")
public class Message {

    /** PK сообщения. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Ссылка на чат, в котором отправлено сообщение (LAZY). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_id", nullable = false)
    private Chat chat;

    /** Отправитель сообщения (пользователь). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private Users sender;

    /** Текст сообщения (максимум 4000 символов). */
    @Column(nullable = false, length = 4000)
    private String content;

    /** Статус сообщения (SENT/DELIVERED/READ). */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private MessageStatus status = MessageStatus.SENT;

    /** Время отправки сообщения. */
    @Column(nullable = false)
    private LocalDateTime sentAt = LocalDateTime.now();

    /** Время последнего редактирования (если сообщение редактировалось). */
    private LocalDateTime editedAt;

    /** Время удаления (логическое удаление), если установлено — сообщение скрыто. */
    private LocalDateTime deletedAt;

    /** Относительный URL к сохранённому вложению (если есть). */
    @Column(length = 1024)
    private String attachmentUrl;

    /** Оригинальное имя вложенного файла. */
    @Column(length = 255)
    private String attachmentName;
}
