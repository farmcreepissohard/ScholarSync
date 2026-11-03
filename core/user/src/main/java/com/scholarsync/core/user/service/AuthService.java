package com.scholarsync.core.user.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.scholarsync.core.user.dto.database.UserAuthDto;
import com.scholarsync.core.user.error.ErrorCode;
import com.scholarsync.core.user.error.exceptions.BaseException;
import com.scholarsync.core.user.model.AuthPayload;
import com.scholarsync.core.user.model.JwtPayload;
import com.scholarsync.core.user.model.LoginRequest;
import com.scholarsync.core.user.model.PasswordRegisterRequest;
import com.scholarsync.core.user.repository.AuthRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthRepository authRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthPayload loginByPassword(LoginRequest request) {
        String email = request.getEmail();
        String password = request.getPassword();

        if (email == null || email.isEmpty()) {
            throw new IllegalArgumentException("email is required");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("password is required");
        }

        UserAuthDto user = authRepo.findUser(email).orElseThrow(() -> new BaseException(ErrorCode.BAD_LOGIN));

        if (!passwordEncoder.matches(password, user.hashPassword())) {
            throw new BaseException(ErrorCode.BAD_LOGIN);
        }

        UUID refreshId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();
        Instant expiredAt = Instant.now().plus(7, ChronoUnit.DAYS);

        int updatedRows = authRepo.insertRefreshToken(user.id(), refreshId, sessionId, expiredAt);
        if (updatedRows == 0) {
            throw new BaseException(ErrorCode.BAD_LOGIN);
        }

        String accessToken = jwtService.generateAccessToken(user.id(), sessionId);
        String refreshToken = jwtService.generateRefreshToken(user.id(), refreshId, sessionId, expiredAt);

        return new AuthPayload(new JwtPayload(accessToken, refreshToken), sessionId);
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
        UUID userId = authRepo.insertUser(name, email, hashPassword).orElseThrow(
                () -> new BaseException(ErrorCode.BAD_REGISTER));

        UUID refreshId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();
        Instant expiredAt = Instant.now().plus(7, ChronoUnit.DAYS);

        int updatedRows = authRepo.insertRefreshToken(userId, refreshId, sessionId, expiredAt);
        if (updatedRows == 0) {
            throw new BaseException(ErrorCode.BAD_REGISTER);
        }

        String accessToken = jwtService.generateAccessToken(userId, sessionId);
        String refreshToken = jwtService.generateRefreshToken(userId, refreshId, sessionId, expiredAt);

        return new AuthPayload(new JwtPayload(accessToken, refreshToken), sessionId);
    }

}
