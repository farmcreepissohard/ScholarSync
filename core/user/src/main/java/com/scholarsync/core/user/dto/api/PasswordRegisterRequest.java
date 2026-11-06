package com.scholarsync.core.user.dto.api;

import jakarta.validation.constraints.NotBlank;

public record PasswordRegisterRequest(@NotBlank(message = "name is required") String name,
        @NotBlank(message = "email is required") String email,
        @NotBlank(message = "password") String password) {
}
