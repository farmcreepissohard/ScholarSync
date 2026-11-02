package com.scholarsync.core.user.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.scholarsync.core.user.entity.UserEntity;

public interface AuthRepository extends JpaRepository<UserEntity, UUID> {

    @Query(value = """

            """, nativeQuery = true)
    int registerUser(String name, String email, @Param("hash_password") String hashPassword);
}
