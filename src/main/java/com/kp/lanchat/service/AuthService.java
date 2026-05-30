package com.kp.lanchat.service;

import com.kp.lanchat.dto.auth.AuthResponse;
import com.kp.lanchat.dto.auth.LoginRequest;
import com.kp.lanchat.dto.auth.RegisterRequest;

/**
 * Сервис аутентификации: регистрация и вход пользователя.
 * IP-адрес передаётся для записи последнего известного IP пользователя.
 */
public interface AuthService {
    /** Зарегистрировать нового пользователя и вернуть токен. */
    AuthResponse register(RegisterRequest request, String ipAddress);

    /** Аутентификация существующего пользователя и выдача токена. */
    AuthResponse login(LoginRequest request, String ipAddress);
}
