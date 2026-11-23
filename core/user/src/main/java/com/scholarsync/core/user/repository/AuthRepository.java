package com.scholarsync.core.user.repository;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.scholarsync.core.user.dto.database.UserAuthDto;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Repository
@RequiredArgsConstructor
@Slf4j
public class AuthRepository {

    private final JdbcClient jdbcClient;

    public Optional<UserAuthDto> findUser(String email) {
        String sql = """
                    SELECT u.id, u.email, ap.hash_password
                    FROM users u
                    JOIN account_password ap ON u.id = ap.user_id
                    WHERE email = :email
                """;

        return jdbcClient.sql(sql)
                .param("email", email)
                .query(UserAuthDto.class)
                .optional();
    }

    public Optional<UUID> insertUser(String name, String email, String hashPassword) {
        String sql = """
                    WITH insert_users AS (
                        INSERT INTO users(name, email)
                        VALUES(:name, :email)
                        ON CONFLICT (email) DO NOTHING
                        RETURNING id
                    )
                    INSERT INTO account_password(user_id, hash_password)
                    SELECT id, :hash_password FROM insert_users
                    RETURNING user_id
                """;
        return jdbcClient.sql(sql)
                .param("name", name)
                .param("email", email)
                .param("hash_password", hashPassword)
                .query(UUID.class)
                .optional();
    }

    public int insertRefreshToken(UUID userId, UUID tokenId, UUID sessionId, OffsetDateTime expiredAt) {
        String sql = """
                    INSERT INTO refresh_tokens(user_id, token_id, session_id, expired_at, updated_at)
                    VALUES(:user_id, :token_id, :session_id, :expired_at, NOW())
                """;
        return jdbcClient.sql(sql)
                .param("user_id", userId)
                .param("token_id", tokenId)
                .param("session_id", sessionId)
                .param("expired_at", expiredAt)
                .update();
    }

    public int revokeToken(UUID userId, UUID tokenId, UUID sessionId) {
        String sql = """
                    UPDATE refresh_tokens
                    SET is_revoke = TRUE,
                        updated_at = NOW()
                    WHERE token_id = :token_id
                        AND user_id = :user_id
                        AND session_id = :session_id
                        AND is_revoke = FALSE
                """;

        return jdbcClient.sql(sql)
                .param("user_id", userId)
                .param("token_id", tokenId)
                .param("session_id", sessionId)
                .update();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public int revokedFamilyToken(UUID userId, UUID sessionId) {
        String sql = """
                    UPDATE refresh_tokens
                    SET is_revoke = TRUE,
                        updated_at = NOW()
                    WHERE session_id = :session_id
                        AND user_id = :user_id
                        AND is_revoke = FALSE
                """;

        return jdbcClient.sql(sql)
                .param("session_id", sessionId)
                .param("user_id", userId)
                .update();
    }
}
