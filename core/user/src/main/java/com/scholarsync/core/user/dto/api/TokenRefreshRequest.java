package com.scholarsync.core.user.dto.api;

import jakarta.validation.constraints.NotBlank;

public record TokenRefreshRequest(@NotBlank(message = "missing refresh token") String refreshToken) {
}
