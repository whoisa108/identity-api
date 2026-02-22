package com.example.identity.service;

import com.example.identity.document.Identity;
import com.example.identity.dto.IdentityDto.*;
import com.example.identity.enums.Role;
import com.example.identity.enums.Status;
import com.example.identity.exception.DuplicateIdentityException;
import com.example.identity.exception.IdentityNotFoundException;
import com.example.identity.repository.IdentityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 身分管理服務層
 *
 * @Slf4j     — Lombok 自動產生 log 物件（等同 Logger log = LoggerFactory.getLogger(...)）
 * @Service   — 標記為業務邏輯層 Bean
 * @RequiredArgsConstructor — 自動生成 final 欄位的建構子（實現建構子注入）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IdentityService {

    private final IdentityRepository identityRepository;

    // ══════════════════════════════════════════════════════════════
    //  CREATE — 新增身分
    // ══════════════════════════════════════════════════════════════

    public IdentityResponse create(CreateRequest request) {
        log.info("新增身分，帳號: {}, Email: {}", request.getUsername(), request.getEmail());

        // 1. 驗證唯一性
        if (identityRepository.existsByUsernameAndDeletedFalse(request.getUsername())) {
            throw DuplicateIdentityException.username(request.getUsername());
        }
        if (identityRepository.existsByEmailAndDeletedFalse(request.getEmail())) {
            throw DuplicateIdentityException.email(request.getEmail());
        }

        // 2. 建立 Document
        Identity identity = new Identity();
        identity.setUsername(request.getUsername());
        identity.setEmail(request.getEmail());
        identity.setDisplayName(request.getDisplayName());
        identity.setPhone(request.getPhone());
        identity.setDepartment(request.getDepartment());
        identity.setTitle(request.getTitle());
        identity.setRole(request.getRole() != null ? request.getRole() : Role.STAFF);
        identity.setStatus(Status.PENDING);   // 新帳號預設為待審核
        identity.setPermissions(request.getPermissions());
        identity.setAvatarUrl(request.getAvatarUrl());
        identity.setBio(request.getBio());

        // 3. 存入 MongoDB（createdAt / updatedAt 由 @EnableMongoAuditing 自動填入）
        Identity saved = identityRepository.save(identity);
        log.info("身分建立成功，ID: {}", saved.getId());

        return IdentityResponse.from(saved);
    }

    // ══════════════════════════════════════════════════════════════
    //  READ — 查詢身分（單筆 & 列表）
    // ══════════════════════════════════════════════════════════════

    /**
     * 依 ID 查詢（單筆）
     */
    public IdentityResponse findById(String id) {
        Identity identity = identityRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> IdentityNotFoundException.byId(id));
        return IdentityResponse.from(identity);
    }

    /**
     * 依帳號查詢（單筆）
     */
    public IdentityResponse findByUsername(String username) {
        Identity identity = identityRepository.findByUsernameAndDeletedFalse(username)
                .orElseThrow(() -> IdentityNotFoundException.byUsername(username));
        return IdentityResponse.from(identity);
    }

    /**
     * 列表查詢（支援關鍵字搜尋、角色/狀態/部門篩選、分頁、排序）
     */
    public PageResponse<IdentityResponse> findAll(QueryParams params) {
        // 建立分頁 + 排序物件
        Sort sort = params.getSortDir().equalsIgnoreCase("asc")
                ? Sort.by(params.getSortBy()).ascending()
                : Sort.by(params.getSortBy()).descending();

        Pageable pageable = PageRequest.of(
                Math.max(0, params.getPage()),
                Math.min(100, Math.max(1, params.getSize())),   // 最多 100 筆/頁
                sort
        );

        Page<Identity> page;

        if (params.getKeyword() != null && !params.getKeyword().isBlank()) {
            // 有關鍵字 → 全文搜尋
            page = identityRepository.searchByKeyword(params.getKeyword().trim(), pageable);

        } else if (params.getDepartment() != null && !params.getDepartment().isBlank()) {
            // 依部門篩選
            page = identityRepository.findByDepartmentAndDeletedFalse(params.getDepartment(), pageable);

        } else if (params.getRole() != null && params.getStatus() != null) {
            // 角色 + 狀態
            page = identityRepository.findByFilters(
                    params.getRole(), params.getRole(),
                    params.getStatus(), params.getStatus(),
                    pageable);

        } else if (params.getRole() != null) {
            // 只篩角色
            page = identityRepository.findByRoleAndDeletedFalse(params.getRole(), pageable);

        } else if (params.getStatus() != null) {
            // 只篩狀態
            page = identityRepository.findByStatusAndDeletedFalse(params.getStatus(), pageable);

        } else {
            // 全部
            page = identityRepository.findByDeletedFalse(pageable);
        }

        List<IdentityResponse> content = page.getContent()
                .stream()
                .map(IdentityResponse::from)
                .toList();

        return PageResponse.<IdentityResponse>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    /**
     * 統計資料（Dashboard）
     */
    public StatsResponse getStats() {
        return StatsResponse.builder()
                .total(identityRepository.countByDeletedFalse())
                .active(identityRepository.countByStatusAndDeletedFalse(Status.ACTIVE))
                .inactive(identityRepository.countByStatusAndDeletedFalse(Status.INACTIVE))
                .suspended(identityRepository.countByStatusAndDeletedFalse(Status.SUSPENDED))
                .pending(identityRepository.countByStatusAndDeletedFalse(Status.PENDING))
                .adminCount(identityRepository.countByRoleAndDeletedFalse(Role.ADMIN))
                .staffCount(identityRepository.countByRoleAndDeletedFalse(Role.STAFF))
                .build();
    }

    // ══════════════════════════════════════════════════════════════
    //  UPDATE — 更新身分資料
    // ══════════════════════════════════════════════════════════════

    /**
     * 更新基本資料（Partial Update：null 欄位不更新）
     */
    public IdentityResponse update(String id, UpdateRequest request) {
        log.info("更新身分 ID: {}", id);

        Identity identity = identityRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> IdentityNotFoundException.byId(id));

        // 只更新有傳入的欄位（null = 保留原值）
        if (request.getDisplayName() != null) identity.setDisplayName(request.getDisplayName());
        if (request.getPhone()       != null) identity.setPhone(request.getPhone());
        if (request.getDepartment()  != null) identity.setDepartment(request.getDepartment());
        if (request.getTitle()       != null) identity.setTitle(request.getTitle());
        if (request.getRole()        != null) identity.setRole(request.getRole());
        if (request.getPermissions() != null) identity.setPermissions(request.getPermissions());
        if (request.getAvatarUrl()   != null) identity.setAvatarUrl(request.getAvatarUrl());
        if (request.getBio()         != null) identity.setBio(request.getBio());

        // updatedAt 由 @LastModifiedDate 自動更新
        Identity updated = identityRepository.save(identity);
        log.info("身分更新成功，ID: {}", id);

        return IdentityResponse.from(updated);
    }

    /**
     * 變更帳號狀態（啟用 / 停用 / 暫停 / 待審）
     */
    public IdentityResponse updateStatus(String id, StatusRequest request) {
        log.info("變更身分狀態 ID: {}，新狀態: {}，原因: {}", id, request.getStatus(), request.getReason());

        Identity identity = identityRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> IdentityNotFoundException.byId(id));

        Status oldStatus = identity.getStatus();
        identity.setStatus(request.getStatus());

        Identity updated = identityRepository.save(identity);
        log.info("狀態變更成功：{} → {}", oldStatus, request.getStatus());

        return IdentityResponse.from(updated);
    }

    // ══════════════════════════════════════════════════════════════
    //  DELETE — 刪除身分（軟刪除）
    // ══════════════════════════════════════════════════════════════

    /**
     * 軟刪除：將 deleted = true，保留資料在 MongoDB 中
     * 好處：可以稽核、可以還原、不影響歷史記錄
     */
    public void softDelete(String id) {
        log.info("軟刪除身分 ID: {}", id);

        Identity identity = identityRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> IdentityNotFoundException.byId(id));

        identity.setDeleted(true);
        identity.setDeletedAt(LocalDateTime.now());
        identity.setStatus(Status.INACTIVE);

        identityRepository.save(identity);
        log.info("身分已標記為刪除，ID: {}", id);
    }

    /**
     * 硬刪除：真正從 MongoDB 移除（通常只有 SUPER_ADMIN 可用）
     */
    public void hardDelete(String id) {
        log.warn("硬刪除身分 ID: {} — 資料將永久移除", id);

        if (!identityRepository.existsById(id)) {
            throw IdentityNotFoundException.byId(id);
        }
        identityRepository.deleteById(id);
    }

    /**
     * 還原被軟刪除的身分
     */
    public IdentityResponse restore(String id) {
        log.info("還原身分 ID: {}", id);

        Identity identity = identityRepository.findById(id)
                .orElseThrow(() -> IdentityNotFoundException.byId(id));

        if (!identity.isDeleted()) {
            throw new IllegalArgumentException("此身分尚未被刪除，無需還原");
        }

        identity.setDeleted(false);
        identity.setDeletedAt(null);
        identity.setStatus(Status.INACTIVE);  // 還原後需重新啟用

        return IdentityResponse.from(identityRepository.save(identity));
    }
}
