package com.scholarsync.core.user.dto.server;

import java.util.UUID;

public record AuthPrinciple(UUID userId, UUID sessionId) {
}
