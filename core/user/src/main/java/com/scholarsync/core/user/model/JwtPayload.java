package com.scholarsync.core.user.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JwtPayload {
    private String accessToken;
    private String refreshToken;
}
