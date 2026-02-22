package com.example.identity.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// ── 資源不存在 ──────────────────────────────────────────────────────
@ResponseStatus(HttpStatus.NOT_FOUND)
public class IdentityNotFoundException extends RuntimeException {
    public IdentityNotFoundException(String message) {
        super(message);
    }

    public static IdentityNotFoundException byId(String id) {
        return new IdentityNotFoundException("找不到 ID 為 [" + id + "] 的身分");
    }

    public static IdentityNotFoundException byUsername(String username) {
        return new IdentityNotFoundException("找不到帳號 [" + username + "]");
    }
}
