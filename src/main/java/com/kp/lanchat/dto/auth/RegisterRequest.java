package com.kp.lanchat.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
/**
 * DTO для регистрации нового пользователя.
 * Содержит обязательные поля логина и пароля, а также необязательное отображаемое имя.
 */
public class RegisterRequest {
    /** Логин пользователя (обязательное поле). */
    @NotBlank
    private String username;

    /** Пароль пользователя (обязательное поле). */
    @NotBlank
    private String password;

    /** Отображаемое имя (никнейм), показывается в UI. */
    private String displayName;
}
