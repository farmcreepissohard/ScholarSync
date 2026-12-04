package com.scholarsync.core.user.dto.server;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public record MatchResponse(
        String id, String name, String university, List<String> ranks,
        String nation, OffsetDateTime deadline, Map<String, Object> metadata) {
}
