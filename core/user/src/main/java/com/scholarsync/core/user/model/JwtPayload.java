package com.scholarsync.core.user.model;

import lombok.Data;

@Data
public class JwtPayload {
    private String accessToken;
    private String refreshToken;
}
