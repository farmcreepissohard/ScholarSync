package com.scholarsync.core.user.service;

import org.springframework.stereotype.Service;

import com.scholarsync.core.user.model.AuthPayload;
import com.scholarsync.core.user.model.LoginRequest;
import com.scholarsync.core.user.model.PasswordRegisterRequest;
import com.scholarsync.core.user.repository.AuthRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
    private AuthRepository authRepo;

    public AuthPayload loginByPassword(LoginRequest request) {
    }

    public AuthPayload registerByPassword(PasswordRegisterRequest request) {
    }

    public void registerByOauth2() {
    }

    public void registerByPasskey() {
    }
}
