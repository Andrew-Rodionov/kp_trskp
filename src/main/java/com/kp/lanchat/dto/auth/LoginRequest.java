package com.kp.lanchat.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
/**
 * DTO для аутентификации пользователя (вход в систему).
 */
public class LoginRequest {
    /** Логин пользователя. */
    @NotBlank
    private String username;

    /** Пароль пользователя. */
    @NotBlank
    private String password;
}
