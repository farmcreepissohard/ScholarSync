package com.scholarsync.core.user.dto.api;

import java.util.List;

import com.scholarsync.core.user.dto.server.MatchResponse;

public record MatchApiWrapper(
        List<MatchResponse> scholarships) {
}
