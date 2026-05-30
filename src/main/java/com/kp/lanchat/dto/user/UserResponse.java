package com.kp.lanchat.dto.user;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {
    /** ID пользователя. */
    private Long id;

    /** Уникальный логин пользователя. */
    private String username;

    /** Короткий тег/метка (опционально). */
    private String tag;

    /** Отображаемое имя пользователя. */
    private String displayName;

    /** Ссылка на аватар пользователя. */
    private String avatarUrl;

    /** Последний известный IP пользователя. */
    private String lastKnownIp;
}
