package com.kp.lanchat.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * DTO ответа после успешной аутентификации.
 * Содержит JWT-токен и имя пользователя.
 */
@Data
@AllArgsConstructor
public class AuthResponse {
    /** JWT-токен для последующих запросов. */
    private String token;

    /** Имя пользователя, для удобства клиента. */
    private String username;
}
