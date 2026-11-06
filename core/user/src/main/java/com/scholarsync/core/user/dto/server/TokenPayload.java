package com.scholarsync.core.user.dto.server;

import java.util.UUID;

public record TokenPayload(UUID tokenId, UUID userId, UUID sessionId) {
}
