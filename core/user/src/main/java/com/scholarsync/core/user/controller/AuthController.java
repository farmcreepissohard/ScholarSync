package com.scholarsync.core.user.controller;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.scholarsync.core.user.model.AuthPayload;
import com.scholarsync.core.user.model.JwtPayload;
import com.scholarsync.core.user.model.LoginRequest;
import com.scholarsync.core.user.model.PasswordRegisterRequest;
import com.scholarsync.core.user.service.AuthService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/auth")
public class AuthController {
    private AuthService authService;

    @PostMapping("/login")
    public AuthPayload postMethodName(@RequestBody LoginRequest request) {
        final AuthPayload payload = authService.loginByPassword(request);
        return payload;
    }

    @PostMapping("/register")
    public AuthPayload postMethodName(@RequestBody PasswordRegisterRequest request) {
        final AuthPayload payload = authService.registerByPassword(request);
        return payload;
    }

    @PostMapping("/refresh")
    public String postMethodName() {
        return "";
    }

}
