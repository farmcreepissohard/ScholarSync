package com.scholarsync.core.user.component;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import lombok.Getter;

@Component
@Getter
public class Properties {
    @Value("${app.secret.jwt-secret-key}")
    private String jwtSecretKey;
}
