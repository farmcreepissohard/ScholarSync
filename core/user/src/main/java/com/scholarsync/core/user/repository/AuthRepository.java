package com.scholarsync.core.user.repository;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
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
            SELECT id, :hash_password FROM insert_users
            RETURNING user_id
            """, nativeQuery = true)
    UUID insertUser(@Param("name") String name, @Param("email") String email,
            @Param("hash_password") String hashPassword);

    @Modifying(clearAutomatically = true)
    @Query(value = """
            INSERT INTO refresh_tokens(user_id, token_id, session_id, expired_at, updated_at)
            VALUES (:user_id::uuid, :token_id::uuid, :session_id::uuid, :expired_at, NOW())
            """, nativeQuery = true)
    int insertRefreshToken(@Param("user_id") UUID userId, @Param("token_id") UUID tokenId,
            @Param("session_id") UUID sessionId, @Param("expired_at") OffsetDateTime expiredAt);

}
