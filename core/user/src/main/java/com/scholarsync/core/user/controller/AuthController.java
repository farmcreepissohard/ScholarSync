package com.scholarsync.core.user.controller;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.scholarsync.core.user.dto.api.AuthPayload;
import com.scholarsync.core.user.dto.api.LoginRequest;
import com.scholarsync.core.user.dto.api.PasswordRegisterRequest;
import com.scholarsync.core.user.dto.api.TokenRefreshRequest;
import com.scholarsync.core.user.service.AuthService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.PostMapping;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/auth")
@Slf4j
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public AuthPayload postMethodName(@RequestBody LoginRequest request) {
        return authService.loginByPassword(request);
    }

    @PostMapping("/register")
    public AuthPayload postMethodName(@RequestBody PasswordRegisterRequest request) {
        return authService.registerByPassword(request);
    }

    @PostMapping("/refresh")
    public AuthPayload postMethodName(@RequestBody TokenRefreshRequest request) {
        return authService.refresh(request);
    }
}
