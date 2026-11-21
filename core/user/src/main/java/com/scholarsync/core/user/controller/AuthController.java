package com.scholarsync.core.user.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.scholarsync.core.user.dto.api.AuthPayload;
import com.scholarsync.core.user.dto.api.LoginRequest;
import com.scholarsync.core.user.dto.api.PasswordRegisterRequest;
import com.scholarsync.core.user.dto.api.TokenRefreshRequest;
import com.scholarsync.core.user.dto.server.AuthPrinciple;
import com.scholarsync.core.user.service.AuthService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/auth")
@Slf4j
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public AuthPayload login(@RequestBody LoginRequest request) {
        return authService.loginByPassword(request);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthPayload registerByPassword(@RequestBody PasswordRegisterRequest request) {
        return authService.registerByPassword(request);
    }

    @PostMapping("/refresh")
    public AuthPayload refresh(@RequestBody TokenRefreshRequest request) {
        return authService.refresh(request);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal AuthPrinciple currentUser) {
        authService.revokedAllToken(currentUser.userId(), currentUser.sessionId());
    }

}
