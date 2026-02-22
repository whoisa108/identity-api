package com.example.identity.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateIdentityException extends RuntimeException {
    public DuplicateIdentityException(String message) {
        super(message);
    }

    public static DuplicateIdentityException username(String username) {
        return new DuplicateIdentityException("帳號 [" + username + "] 已被使用");
    }

    public static DuplicateIdentityException email(String email) {
        return new DuplicateIdentityException("Email [" + email + "] 已被註冊");
    }
}
