package com.kp.lanchat.controller;

import com.kp.lanchat.dto.auth.AuthResponse;
import com.kp.lanchat.dto.auth.LoginRequest;
import com.kp.lanchat.dto.auth.RegisterRequest;
import com.kp.lanchat.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public AuthResponse register(@RequestBody @Valid RegisterRequest request, HttpServletRequest servletRequest) {
        return authService.register(request, servletRequest.getRemoteAddr());
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody @Valid LoginRequest request, HttpServletRequest servletRequest) {
        return authService.login(request, servletRequest.getRemoteAddr());
    }
}
