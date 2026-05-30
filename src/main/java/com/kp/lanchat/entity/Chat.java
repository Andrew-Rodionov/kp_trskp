package com.kp.lanchat.entity;

import com.kp.lanchat.entity.enums.ChatType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "chat")
public class Chat {

    /** PK чата. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Тип чата: PRIVATE или GROUP. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ChatType type;

    /** Заголовок/название чата (для групповых чатов). */
    @Column(length = 120)
    private String title;

    /** Пользователь, создавший чат (опционально). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private Users createdBy;

    /** Время создания чата. */
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
