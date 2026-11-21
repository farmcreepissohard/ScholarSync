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
                    RETURNING id
                    ON CONFLICT DO NOTHING
                """;

        return jdbcClient.sql(sql)
                .param("user_id", userId)
                .param("file_hash", fileHash)
                .query(UUID.class)
                .optional();
    }

    public int completeFile(UUID userId, UUID fileId, String objectKey) {
        String sql = """
                    UPDATE files
                    SET object_key = :object_key
                    WHERE user_id = :user_id
                        AND id = :file_id
                """;

        return jdbcClient.sql(sql)
                .param("user_id", userId)
                .param("file_id", fileId)
                .param("object_key", objectKey)
                .update();
    }
}
