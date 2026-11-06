package com.scholarsync.core.user.error;

import org.springframework.http.HttpStatus;

import lombok.Getter;

@Getter
public enum ErrorCode {
    BAD_REGISTER("REGISTER_001", "Email has been used", HttpStatus.BAD_REQUEST),
    BAD_LOGIN("LOGIN_001", "Email or password is incorrect", HttpStatus.BAD_REQUEST),
    BAD_REFRESH("REFRESH_001", "Unauthorized", HttpStatus.UNAUTHORIZED);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
