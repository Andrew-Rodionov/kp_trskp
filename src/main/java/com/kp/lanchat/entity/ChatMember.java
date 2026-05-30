package com.kp.lanchat.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "chat_member",
       uniqueConstraints = @UniqueConstraint(name = "uk_chat_member_chat_user", columnNames = {"chat_id", "user_id"}))
public class ChatMember {

    /** PK записи участия пользователя в чате. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Ссылка на чат. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_id", nullable = false)
    private Chat chat;

    /** Ссылка на пользователя в чате. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    /** Время присоединения пользователя к чату. */
    @Column(nullable = false)
    private LocalDateTime joinedAt = LocalDateTime.now();
}
