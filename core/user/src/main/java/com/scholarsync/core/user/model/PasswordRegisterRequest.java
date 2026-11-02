package com.scholarsync.core.user.model;

import lombok.Data;

@Data
public class PasswordRegisterRequest {
    private String name;
    private String email;
    private String password;
}
