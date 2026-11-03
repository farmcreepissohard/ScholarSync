package com.scholarsync.core.user.service;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.scholarsync.core.user.error.ErrorCode;
import com.scholarsync.core.user.error.exceptions.BaseException;
import com.scholarsync.core.user.model.AuthPayload;
import com.scholarsync.core.user.model.LoginRequest;
import com.scholarsync.core.user.model.PasswordRegisterRequest;
import com.scholarsync.core.user.repository.AuthRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthRepository authRepo;
    private final PasswordEncoder passwordEncoder;

    public AuthPayload loginByPassword(LoginRequest request) {
        return new AuthPayload();
    }

    public AuthPayload registerByPassword(PasswordRegisterRequest request) {
        String name = request.getName();
        String email = request.getEmail();
        String password = request.getPassword();

        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("name is required");
        }
        if (email == null || email.isEmpty()) {
            throw new IllegalArgumentException("email is required");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("password is required");
        }

        String hashPassword = passwordEncoder.encode(password);
        Optional<UUID> userIdOption = authRepo.insertUser(name, email, hashPassword);
        if (userIdOption.isEmpty()) {
            throw new BaseException(ErrorCode.BAD_REGISTER);
        }

        UUID tokenId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();

        authRepo.insertRefreshToken(userIdOption.get(), tokenId, sessionId,
                OffsetDateTime.now().plusDays(7));

        return new AuthPayload();
    }

    // public void registerByOauth2() {
    // }

    // public void registerByPasskey() {
    // }
}
