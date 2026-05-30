package com.kp.lanchat.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "users")
public class Users {

    /** PK — уникальный идентификатор пользователя. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Уникальный логин пользователя (используется для входа). */
    @Column(nullable = false, unique = true, length = 40)
    private String username;

    /** Уникальный тег/метка пользователя (например @john). */
    @Column(nullable = false, unique = true, length = 64)
    private String tag;

    /** Хеш пароля (не сериализуется в JSON). */
    @Column(nullable = false)
    @JsonIgnore
    private String passwordHash;

    /** Отображаемое имя пользователя (никнейм). */
    @Column(length = 160)
    private String displayName;

    /** Относительный URL до аватара (папка uploads/avatars). */
    @Column(length = 255)
    private String avatarUrl;

    /** Последний известный IP-адрес пользователя (опционально). */
    @Column(length = 45)
    private String lastKnownIp;

    /** Время создания записи пользователя. */
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
