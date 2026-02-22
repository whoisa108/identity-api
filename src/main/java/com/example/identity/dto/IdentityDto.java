package com.example.identity.dto;

import com.example.identity.document.Identity;
import com.example.identity.enums.Role;
import com.example.identity.enums.Status;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

public class IdentityDto {

    // ═══════════════════════════════════════════════════════════════
    //  REQUEST DTOs（前端傳入）
    // ═══════════════════════════════════════════════════════════════

    /**
     * 新增身分
     */
    @Data
    public static class CreateRequest {

        @NotBlank(message = "帳號不得空白")
        @Size(min = 3, max = 30, message = "帳號長度 3~30 字元")
        @Pattern(regexp = "^[a-zA-Z0-9_.-]+$", message = "帳號只能包含英文、數字、底線、點、連字號")
        private String username;

        @NotBlank(message = "Email 不得空白")
        @Email(message = "Email 格式不正確")
        private String email;

        @NotBlank(message = "顯示名稱不得空白")
        @Size(max = 50, message = "顯示名稱最多 50 字")
        private String displayName;

        @Pattern(regexp = "^(\\+?\\d{1,3})?[-.\\s]?(\\(?\\d{1,4}\\)?)[-.\\s]?\\d{1,4}[-.\\s]?\\d{1,9}$",
                 message = "電話格式不正確")
        private String phone;

        @Size(max = 50, message = "部門名稱最多 50 字")
        private String department;

        @Size(max = 50, message = "職稱最多 50 字")
        private String title;

        private Role role = Role.STAFF;

        private List<String> permissions;

        private String avatarUrl;

        @Size(max = 200, message = "個人簡介最多 200 字")
        private String bio;
    }

    /**
     * 更新身分（全部欄位可選，null = 不更新）
     */
    @Data
    public static class UpdateRequest {

        @Size(max = 50, message = "顯示名稱最多 50 字")
        private String displayName;

        @Pattern(regexp = "^(\\+?\\d{1,3})?[-.\\s]?(\\(?\\d{1,4}\\)?)[-.\\s]?\\d{1,4}[-.\\s]?\\d{1,9}$",
                 message = "電話格式不正確")
        private String phone;

        @Size(max = 50, message = "部門名稱最多 50 字")
        private String department;

        @Size(max = 50, message = "職稱最多 50 字")
        private String title;

        private Role role;

        private List<String> permissions;

        private String avatarUrl;

        @Size(max = 200, message = "個人簡介最多 200 字")
        private String bio;
    }

    /**
     * 變更狀態
     */
    @Data
    public static class StatusRequest {
        @NotNull(message = "狀態不得為空")
        private Status status;

        private String reason;  // 變更原因（選填）
    }

    /**
     * 查詢參數（分頁 + 篩選）
     */
    @Data
    public static class QueryParams {
        private String keyword;         // 關鍵字搜尋
        private Role role;              // 依角色篩選
        private Status status;          // 依狀態篩選
        private String department;      // 依部門篩選

        private int page = 0;
        private int size = 10;
        private String sortBy = "createdAt";    // 排序欄位
        private String sortDir = "desc";        // asc / desc
    }

    // ═══════════════════════════════════════════════════════════════
    //  RESPONSE DTOs（回傳給前端）
    // ═══════════════════════════════════════════════════════════════

    /**
     * 身分完整資料（列表 & 詳情都用這個）
     * 用 @Builder 方便建立，用靜態工廠方法從 Document 轉換
     */
    @Data
    @Builder
    public static class IdentityResponse {
        private String id;
        private String username;
        private String email;
        private String displayName;
        private String phone;
        private String department;
        private String title;
        private String role;
        private String status;
        private List<String> permissions;
        private String avatarUrl;
        private String bio;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private String createdBy;

        /**
         * Document → Response DTO 轉換
         * 集中在這裡，避免轉換邏輯散落各處
         */
        public static IdentityResponse from(Identity identity) {
            return IdentityResponse.builder()
                    .id(identity.getId())
                    .username(identity.getUsername())
                    .email(identity.getEmail())
                    .displayName(identity.getDisplayName())
                    .phone(identity.getPhone())
                    .department(identity.getDepartment())
                    .title(identity.getTitle())
                    .role(identity.getRole() != null ? identity.getRole().name() : null)
                    .status(identity.getStatus() != null ? identity.getStatus().name() : null)
                    .permissions(identity.getPermissions())
                    .avatarUrl(identity.getAvatarUrl())
                    .bio(identity.getBio())
                    .createdAt(identity.getCreatedAt())
                    .updatedAt(identity.getUpdatedAt())
                    .createdBy(identity.getCreatedBy())
                    .build();
        }
    }

    /**
     * 統計資料（Dashboard 用）
     */
    @Data
    @Builder
    public static class StatsResponse {
        private long total;
        private long active;
        private long inactive;
        private long suspended;
        private long pending;
        private long adminCount;
        private long staffCount;
    }

    /**
     * 統一分頁回應包裝
     */
    @Data
    @Builder
    public static class PageResponse<T> {
        private List<T> content;
        private int page;
        private int size;
        private long totalElements;
        private int totalPages;
        private boolean first;
        private boolean last;
    }

    /**
     * 統一 API 回應格式
     */
    @Data
    @Builder
    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;
        private LocalDateTime timestamp;

        public static <T> ApiResponse<T> ok(String message, T data) {
            return ApiResponse.<T>builder()
                    .success(true)
                    .message(message)
                    .data(data)
                    .timestamp(LocalDateTime.now())
                    .build();
        }

        public static <T> ApiResponse<T> ok(T data) {
            return ok("操作成功", data);
        }
    }
}
