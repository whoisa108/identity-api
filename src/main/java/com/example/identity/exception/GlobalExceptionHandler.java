package com.example.identity.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 全域例外處理器
 * 所有 Controller 拋出的 Exception 統一在這裡攔截並格式化回傳
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ── 404 找不到 ──────────────────────────────────────────────────
    @ExceptionHandler(IdentityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(IdentityNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // ── 409 重複資料 ───────────────────────────────────────────────
    @ExceptionHandler(DuplicateIdentityException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateIdentityException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    // ── 400 驗證失敗（@Valid）──────────────────────────────────────
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        // 收集所有欄位的錯誤訊息，格式：{欄位: 錯誤原因, ...}
        Map<String, String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "驗證失敗",
                        (existing, replacement) -> existing  // 同欄位多個錯誤取第一個
                ));

        ErrorResponse error = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .error("驗證失敗")
                .message("請檢查輸入欄位")
                .details(fieldErrors)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.badRequest().body(error);
    }

    // ── 400 非法參數 ───────────────────────────────────────────────
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // ── 500 未預期錯誤 ─────────────────────────────────────────────
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "伺服器內部錯誤，請稍後再試");
    }

    // ── 工具方法 ───────────────────────────────────────────────────
    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message) {
        ErrorResponse error = ErrorResponse.builder()
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(status).body(error);
    }

    // ── 錯誤回應格式 ───────────────────────────────────────────────
    @lombok.Data
    @lombok.Builder
    public static class ErrorResponse {
        private int status;
        private String error;
        private String message;
        private Map<String, String> details;   // 只有驗證錯誤時才有
        private LocalDateTime timestamp;
    }
}
