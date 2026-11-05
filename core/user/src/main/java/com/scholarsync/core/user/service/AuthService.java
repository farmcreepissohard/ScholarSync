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

    public AuthPayload loginByPassword(LoginRequest request) {
        String email = request.email();
        String password = request.password();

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
        OffsetDateTime expiredAt = OffsetDateTime.now().plus(7, ChronoUnit.DAYS);

        int updatedRows = authRepo.insertRefreshToken(user.id(), refreshId, sessionId, expiredAt);
        if (updatedRows == 0) {
            throw new BaseException(ErrorCode.BAD_LOGIN);
        }

        String accessToken = jwtService.generateAccessToken(user.id(), sessionId);
        String refreshToken = jwtService.generateRefreshToken(user.id(), refreshId, sessionId, expiredAt);

        return new AuthPayload(accessToken, refreshToken);
    }

    public AuthPayload registerByPassword(PasswordRegisterRequest request) {
        String name = request.name();
        String email = request.email();
        String password = request.password();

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
        OffsetDateTime expiredAt = OffsetDateTime.now().plus(7, ChronoUnit.DAYS);

        int updatedRows = authRepo.insertRefreshToken(userId, refreshId, sessionId, expiredAt);
        if (updatedRows == 0) {
            throw new BaseException(ErrorCode.BAD_REGISTER);
        }

        String accessToken = jwtService.generateAccessToken(userId, sessionId);
        String refreshToken = jwtService.generateRefreshToken(userId, refreshId, sessionId, expiredAt);

        return new AuthPayload(accessToken, refreshToken);
    }

    @Transactional
    public AuthPayload refresh(TokenRefreshRequest request) {
        String refreshToken = request.refreshToken();

        TokenPayload payload = jwtService.verifyRefreshToken(refreshToken);
        UUID tokenId = payload.tokenId();
        UUID userId = payload.userId();
        UUID sessionId = payload.sessionId();

        int updatedRows = authRepo.revokeToken(userId, tokenId, sessionId);
        if (updatedRows == 0) {
            log.warn("session id: {}", sessionId);
            updatedRows = authRepo.revokedFamilyToken(sessionId);
            log.warn("updated rows: {}", updatedRows);

            throw new BaseException(ErrorCode.BAD_REFRESH);
        }

        UUID newTokenId = UUID.randomUUID();
        OffsetDateTime expiredAt = OffsetDateTime.now().plus(7, ChronoUnit.DAYS);

        updatedRows = authRepo.insertRefreshToken(userId, newTokenId, sessionId, expiredAt);
        if (updatedRows == 0) {
            throw new BaseException(ErrorCode.BAD_REFRESH);
        }

        String newAccessToken = jwtService.generateAccessToken(userId, sessionId);
        String newRefreshToken = jwtService.generateRefreshToken(userId, newTokenId, sessionId, expiredAt);

        return new AuthPayload(newAccessToken, newRefreshToken);
    }

}
