package com.scholarsync.core.user.dto.server;

import java.util.List;

public record MatchRequest(List<String> targetRanks, String nationality, String cleanText, int limit) {
}
