package com.scholarsync.core.user.client;

import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.scholarsync.core.user.dto.api.MatchApiWrapper;
import com.scholarsync.core.user.dto.server.ExtractedProfile;
import com.scholarsync.core.user.dto.server.MatchRequest;
import com.scholarsync.core.user.dto.server.MatchResponse;

@Component
public class ScholarshipClient {
    private final RestClient restClient;

    public ScholarshipClient(@Value("${services.scholarship.url}") String baseUrl) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    public List<MatchResponse> matchScholarships(ExtractedProfile profile, int limit) {
        var payload = new MatchRequest(
                profile.targetRanks(),
                profile.nationality(),
                profile.cleanText(),
                limit);

        MatchApiWrapper response = restClient.post()
                .uri("/internal/api/v1/scholarships/match")
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });

        return (response != null && response.scholarships() != null)
                ? response.scholarships()
                : List.of();
    }
}
