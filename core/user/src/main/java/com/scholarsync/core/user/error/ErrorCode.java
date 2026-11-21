package com.scholarsync.core.user.error;

import org.springframework.http.HttpStatus;

import lombok.Getter;

@Getter
public enum ErrorCode {
    BAD_REGISTER("REGISTER_001", "Email has been used", HttpStatus.BAD_REQUEST),
    BAD_LOGIN("LOGIN_001", "Email or password is incorrect", HttpStatus.BAD_REQUEST),
    BAD_REFRESH("REFRESH_001", "Unauthorized", HttpStatus.UNAUTHORIZED),
    FILE_READ_BYTE("FILE_READ_BYTE", "Can not read in bytes", HttpStatus.NOT_ACCEPTABLE),
    FILE_ALGORITHM("FILE_ALGORITHM", "Something went wrong, pleaese try again later", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_INVALID("FILE_INVALID", "Invalid file type, file type must be pdf", HttpStatus.UNSUPPORTED_MEDIA_TYPE),
    FILE_SAME_EXISTED("FILE_SAME_EXISTED", "This file has the same content as your existed file",
            HttpStatus.NOT_ACCEPTABLE);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
