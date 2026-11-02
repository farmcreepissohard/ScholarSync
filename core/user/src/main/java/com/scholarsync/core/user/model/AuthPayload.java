package com.scholarsync.core.user.model;

import lombok.Data;

@Data
public class AuthPayload {
    private JwtPayload jwt;
    private String sessionId;
}
