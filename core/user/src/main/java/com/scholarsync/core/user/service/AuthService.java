package com.scholarsync.core.user.service;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scholarsync.core.user.dto.api.AuthPayload;
import com.scholarsync.core.user.dto.api.LoginRequest;
import com.scholarsync.core.user.dto.api.PasswordRegisterRequest;
import com.scholarsync.core.user.dto.api.TokenRefreshRequest;
import com.scholarsync.core.user.dto.database.UserAuthDto;
import com.scholarsync.core.user.dto.server.TokenPayload;
import com.scholarsync.core.user.error.ErrorCode;
import com.scholarsync.core.user.error.exceptions.BaseException;
import com.scholarsync.core.user.repository.AuthRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthRepository authRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthPayload loginByPassword(LoginRequest request) {
        String email = request.email();
        String password = request.password();

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("email is required");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("password is required");
        }

        UserAuthDto user = authRepo.findUser(email).orElseThrow(() -> new BaseException(ErrorCode.BAD_LOGIN));

        if (!passwordEncoder.matches(password, user.hashPassword())) {
            throw new BaseException(ErrorCode.BAD_LOGIN);
        }

        return issueTokens(user.id(), UUID.randomUUID(), ErrorCode.BAD_LOGIN);
    }

    public AuthPayload registerByPassword(PasswordRegisterRequest request) {
        String name = request.name();
        String email = request.email();
        String password = request.password();

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is required");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("email is required");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("password is required");
        }

        String hashPassword = passwordEncoder.encode(password);

        UUID userId = authRepo.insertUser(name, email, hashPassword).orElseThrow(
                () -> new BaseException(ErrorCode.BAD_REGISTER));

        return issueTokens(userId, UUID.randomUUID(), ErrorCode.BAD_REGISTER);
    }

    @Transactional
    public AuthPayload refresh(TokenRefreshRequest request) {
        String refreshToken = request.refreshToken();

        if (refreshToken == null || refreshToken.isBlank()) {
            throw new IllegalArgumentException("missing refresh token");
        }

        TokenPayload payload = jwtService.verifyRefreshToken(refreshToken);
        UUID tokenId = payload.tokenId();
        UUID userId = payload.userId();
        UUID sessionId = payload.sessionId();

        int updatedRows = authRepo.revokeToken(userId, tokenId, sessionId);
        if (updatedRows == 0) {
            int revokedCount = authRepo.revokedFamilyToken(userId, sessionId);
            log.warn("[SECURITY] Reuse token detected! Session: {}, newly revoked tokens: {}", sessionId, revokedCount);
            throw new BaseException(ErrorCode.BAD_REFRESH);
        }

        return issueTokens(userId, sessionId, ErrorCode.BAD_REFRESH);
    }

    public void revokedAllToken(UUID userId, UUID sessionId) {
        if (userId == null) {
            throw new IllegalArgumentException("missing user id");
        }
        if (sessionId == null) {
            throw new IllegalArgumentException("missing session id");
        }
        authRepo.revokedFamilyToken(userId, sessionId);
    }

    private AuthPayload issueTokens(UUID userId, UUID sessionId, ErrorCode fallbackError) {
        UUID tokenId = UUID.randomUUID();
        OffsetDateTime expiredAt = OffsetDateTime.now().plus(7, ChronoUnit.DAYS);

        int updatedRows = authRepo.insertRefreshToken(userId, tokenId, sessionId, expiredAt);
        if (updatedRows == 0) {
            throw new BaseException(fallbackError);
        }

        String newAccessToken = jwtService.generateAccessToken(userId, sessionId);
        String newRefreshToken = jwtService.generateRefreshToken(userId, tokenId, sessionId, expiredAt);

        return new AuthPayload(newAccessToken, newRefreshToken);
    }

}
