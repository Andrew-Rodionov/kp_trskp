package com.kp.lanchat.service.impl;

import com.kp.lanchat.dto.auth.AuthResponse;
import com.kp.lanchat.dto.auth.LoginRequest;
import com.kp.lanchat.dto.auth.RegisterRequest;
import com.kp.lanchat.entity.Users;
import com.kp.lanchat.repository.UsersRepository;
import com.kp.lanchat.security.JwtService;
import com.kp.lanchat.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    /**
     * Сервис аутентификации: регистрация и вход с генерацией JWT.
     * Записывает последний известный IP пользователя.
     */

    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Override
    public AuthResponse register(RegisterRequest request, String ipAddress) {
        // Регистрация нового пользователя: валидация, хеширование пароля, сохранение
        if (usersRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }
        Users user = new Users();
        user.setUsername(request.getUsername());
        user.setTag("@" + request.getUsername().toLowerCase());
        user.setDisplayName(request.getDisplayName());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setLastKnownIp(ipAddress);
        usersRepository.save(user);
        return new AuthResponse(jwtService.generateToken(user.getUsername()), user.getUsername());
    }

    @Override
    public AuthResponse login(LoginRequest request, String ipAddress) {
        // Аутентификация через AuthenticationManager и обновление IP
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        Users user = usersRepository.findByUsername(request.getUsername()).orElseThrow();
        user.setLastKnownIp(ipAddress);
        usersRepository.save(user);
        return new AuthResponse(jwtService.generateToken(user.getUsername()), user.getUsername());
    }
}
