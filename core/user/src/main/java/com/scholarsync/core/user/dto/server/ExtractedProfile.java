package com.scholarsync.core.user.dto.server;

import java.util.List;

public record ExtractedProfile(
                String currentDegree,
                List<String> targetRanks,
                String nationality,
                // List<String> language,
                // List<String> fieldsOfStudy,
                Double gpa, Double ielts, String cleanText) {
}
