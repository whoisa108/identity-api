package com.example.identity.controller;

import com.example.identity.dto.IdentityDto.*;
import com.example.identity.service.IdentityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 身分管理 REST Controller
 *
 * 完整 CRUD 路由設計：
 *   POST   /api/identities          → 新增
 *   GET    /api/identities          → 列表（支援篩選、搜尋、分頁）
 *   GET    /api/identities/stats    → 統計資料
 *   GET    /api/identities/{id}     → 單筆查詢
 *   PUT    /api/identities/{id}     → 更新
 *   PATCH  /api/identities/{id}/status  → 只變更狀態
 *   DELETE /api/identities/{id}     → 軟刪除
 *   DELETE /api/identities/{id}/hard   → 硬刪除（永久）
 *   PUT    /api/identities/{id}/restore → 還原刪除
 */
@RestController
@RequestMapping("/api/identities")
@RequiredArgsConstructor
public class IdentityController {

    private final IdentityService identityService;

    // ── CREATE ─────────────────────────────────────────────────────

    /**
     * POST /api/identities
     * 新增一筆身分，回傳 201 Created
     */
    @PostMapping
    public ResponseEntity<ApiResponse<IdentityResponse>> create(
            @Valid @RequestBody CreateRequest request) {

        IdentityResponse response = identityService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("身分建立成功", response));
    }

    // ── READ ───────────────────────────────────────────────────────

    /**
     * GET /api/identities?keyword=&role=&status=&department=&page=0&size=10&sortBy=createdAt&sortDir=desc
     * 取得身分列表（支援多種篩選、分頁、排序）
     */
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<IdentityResponse>>> findAll(
            @ModelAttribute QueryParams params) {
        // @ModelAttribute 把 URL 查詢參數自動映射到物件，等同多個 @RequestParam

        PageResponse<IdentityResponse> page = identityService.findAll(params);
        return ResponseEntity.ok(ApiResponse.ok(page));
    }

    /**
     * GET /api/identities/stats
     * 取得統計數字（Dashboard 用）
     * ⚠️ 必須放在 /{id} 之前，否則 Spring 會把 "stats" 當作 id
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<StatsResponse>> getStats() {
        return ResponseEntity.ok(ApiResponse.ok("統計資料", identityService.getStats()));
    }

    /**
     * GET /api/identities/{id}
     * 依 MongoDB ObjectId 查詢單筆
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<IdentityResponse>> findById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(identityService.findById(id)));
    }

    /**
     * GET /api/identities/username/{username}
     * 依帳號查詢
     */
    @GetMapping("/username/{username}")
    public ResponseEntity<ApiResponse<IdentityResponse>> findByUsername(
            @PathVariable String username) {
        return ResponseEntity.ok(ApiResponse.ok(identityService.findByUsername(username)));
    }

    // ── UPDATE ─────────────────────────────────────────────────────

    /**
     * PUT /api/identities/{id}
     * 更新身分資料（Partial：null 欄位保留原值）
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<IdentityResponse>> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateRequest request) {

        return ResponseEntity.ok(ApiResponse.ok("身分更新成功", identityService.update(id, request)));
    }

    /**
     * PATCH /api/identities/{id}/status
     * 只變更狀態（ACTIVE / INACTIVE / SUSPENDED / PENDING）
     * 使用 PATCH 而不是 PUT，因為只改部分資料
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<IdentityResponse>> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody StatusRequest request) {

        return ResponseEntity.ok(
                ApiResponse.ok("狀態更新為 " + request.getStatus(), identityService.updateStatus(id, request)));
    }

    // ── DELETE ─────────────────────────────────────────────────────

    /**
     * DELETE /api/identities/{id}
     * 軟刪除（標記 deleted=true，資料保留在 DB）
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> softDelete(@PathVariable String id) {
        identityService.softDelete(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("身分已刪除（軟刪除，資料保留）")
                .build());
    }

    /**
     * DELETE /api/identities/{id}/hard
     * 硬刪除（永久移除，謹慎使用）
     */
    @DeleteMapping("/{id}/hard")
    public ResponseEntity<ApiResponse<Void>> hardDelete(@PathVariable String id) {
        identityService.hardDelete(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("身分已永久刪除")
                .build());
    }

    /**
     * PUT /api/identities/{id}/restore
     * 還原被軟刪除的身分
     */
    @PutMapping("/{id}/restore")
    public ResponseEntity<ApiResponse<IdentityResponse>> restore(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok("身分已還原", identityService.restore(id)));
    }
}
