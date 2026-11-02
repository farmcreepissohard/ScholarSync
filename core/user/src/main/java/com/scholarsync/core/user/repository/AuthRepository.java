package com.scholarsync.core.user.repository;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.scholarsync.core.user.entity.UserEntity;

public interface AuthRepository extends JpaRepository<UserEntity, UUID> {

    @Query(value = """
            WITH insert_users AS (
                INSERT INTO users(name, email)
                VALUES(:name, :email)
                RETURNING id
            )
            INSERT INTO account_password(user_id, hash_password)
            VALUES (SELECT id FROM insert_users,:hash_password)
            RETURNING user_id
            """, nativeQuery = true)
    int registerUser(String name, String email, @Param("hash_password") String hashPassword);

    @Query(value = """
            INSERT INTO refresh_tokens(user_id, token_id, session_id, expired_at, updated_at)
            VALUES (:user_id, :token_id, :session_id, :expired_at, NOW())
            """, nativeQuery = true)
    int insertRefreshToken(@Param("user_id") String userId, @Param("token_id") String tokenId,
            @Param("session_id") String sessionId, @Param("expired_at") OffsetDateTime expiredAt);
}
