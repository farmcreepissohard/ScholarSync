package com.scholarsync.core.user.error;

import org.springframework.http.HttpStatus;

import lombok.Getter;

@Getter
public enum ErrorCode {
    BAD_REGISTER("REGISTER_001", "Email has been used", HttpStatus.BAD_REQUEST),
    BAD_LOGIN("LOGIN_001", "email or password in correct", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
