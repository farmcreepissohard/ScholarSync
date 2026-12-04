package com.scholarsync.core.user.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Repository
@RequiredArgsConstructor
@Slf4j
public class FileRepository {
    private final JdbcClient jdbcClient;

    public Optional<UUID> insertFileSeat(UUID userId, String fileHash) {
        String sql = """
                    INSERT INTO files (user_id, file_hash)
                    VALUES (:user_id, :file_hash)
                    ON CONFLICT (user_id, file_hash)
                    DO UPDATE SET created_at = NOW()
                    WHERE object_key IS NULL
                    RETURNING id
                """;

        return jdbcClient.sql(sql)
                .param("user_id", userId)
                .param("file_hash", fileHash)
                .query(UUID.class)
                .optional();
    }

    public int completeFile(UUID userId, UUID fileId, String objectKey, String extractedProfile) {
        String sql = """
                    UPDATE files
                    SET object_key = :object_key,
                        extracted_profile = :extracted_profile
                    WHERE user_id = :user_id
                        AND id = :file_id
                """;

        return jdbcClient.sql(sql)
                .param("user_id", userId)
                .param("file_id", fileId)
                .param("object_key", objectKey)
                .param("extracted_profile", extractedProfile)
                .update();
    }

    public int deleteFileSeat(UUID userId, UUID fileId) {
        String sql = """
                DELETE FROM files
                WHERE user_id = :user_id
                    AND id = :file_id
                """;

        return jdbcClient.sql(sql)
                .param("user_id", userId)
                .param("file_id", fileId)
                .update();
    }

    public Optional<String> getRawExtractedFile(UUID userId, UUID fileId) {
        String sql = """
                SELECT extracted_profile::TEXT
                FROM files
                WHERE user_id = :user_id
                    AND id = :file_id
                    AND extracted_profile IS NOT NULL
                """;

        return jdbcClient.sql(sql)
                .param("user_id", userId)
                .param("file_id", fileId)
                .query(String.class)
                .optional();
    }
}
