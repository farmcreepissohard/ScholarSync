package com.scholarsync.core.user.dto.database;

import java.util.UUID;

public record UserAuthDto(UUID id, String email, String hashPassword) {
}
