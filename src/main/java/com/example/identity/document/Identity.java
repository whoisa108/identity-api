package com.example.identity.document;

import com.example.identity.enums.Role;
import com.example.identity.enums.Status;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.*;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.List;

/**
 * MongoDB Document — 對應到 identity_db.identities 這個 Collection
 *
 * @Document(collection = "identities")
 *   → 指定 MongoDB collection 名稱（相當於 SQL 的 table）
 *
 * @Id → 對應 MongoDB 的 _id 欄位
 *
 * @Indexed(unique = true)
 *   → 在 MongoDB 建立唯一索引，確保 email 不重複且查詢快速
 *
 * @CreatedDate / @LastModifiedDate
 *   → 需要 @EnableMongoAuditing，自動填入建立/修改時間
 */
@Document(collection = "identities")
@Data
@NoArgsConstructor
public class Identity {

    @Id
    private String id;   // MongoDB 的 ObjectId，以 String 表示

    // ── 基本資料 ───────────────────────────────────────────────────

    @Field("username")
    @Indexed(unique = true)
    private String username;

    @Field("email")
    @Indexed(unique = true)
    private String email;

    @Field("display_name")
    private String displayName;

    @Field("phone")
    private String phone;

    @Field("department")
    private String department;   // 部門

    @Field("title")
    private String title;        // 職稱

    // ── 身分 & 權限 ────────────────────────────────────────────────

    @Field("role")
    private Role role = Role.STAFF;

    @Field("status")
    private Status status = Status.PENDING;

    @Field("permissions")
    private List<String> permissions;   // 額外細粒度權限，如 ["read:reports", "write:config"]

    // ── 聯絡 & 個人資料 ────────────────────────────────────────────

    @Field("avatar_url")
    private String avatarUrl;

    @Field("bio")
    private String bio;

    // ── 審計欄位（自動填入）────────────────────────────────────────

    @CreatedDate
    @Field("created_at")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Field("updated_at")
    private LocalDateTime updatedAt;

    @CreatedBy
    @Field("created_by")
    private String createdBy;         // 誰建立的（可接 Spring Security）

    // ── 軟刪除 ─────────────────────────────────────────────────────

    @Field("deleted")
    private boolean deleted = false;  // 軟刪除：不真正從 DB 刪除

    @Field("deleted_at")
    private LocalDateTime deletedAt;
}
