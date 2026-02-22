package com.example.identity.repository;

import com.example.identity.document.Identity;
import com.example.identity.enums.Role;
import com.example.identity.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.Optional;

/**
 * MongoRepository<Identity, String>
 *   → Identity  = Document 型別
 *   → String    = ID 型別（MongoDB ObjectId 的字串形式）
 *
 * Spring Data 會自動依照方法名稱產生查詢：
 *   findByEmail       → db.identities.find({email: ?})
 *   findByRoleAndStatus → db.identities.find({role: ?, status: ?})
 *
 * @Query 可以寫自訂的 MongoDB JSON 查詢語法
 */
public interface IdentityRepository extends MongoRepository<Identity, String> {

    // ── 基本查詢（Spring Data 自動實作）────────────────────────────

    Optional<Identity> findByUsernameAndDeletedFalse(String username);

    Optional<Identity> findByEmailAndDeletedFalse(String email);

    Optional<Identity> findByIdAndDeletedFalse(String id);

    boolean existsByUsernameAndDeletedFalse(String username);

    boolean existsByEmailAndDeletedFalse(String email);

    // ── 分頁查詢 ──────────────────────────────────────────────────

    // 取得所有未刪除的身分（分頁）
    Page<Identity> findByDeletedFalse(Pageable pageable);

    // 依角色查詢（分頁）
    Page<Identity> findByRoleAndDeletedFalse(Role role, Pageable pageable);

    // 依狀態查詢（分頁）
    Page<Identity> findByStatusAndDeletedFalse(Status status, Pageable pageable);

    // 依部門查詢（分頁）
    Page<Identity> findByDepartmentAndDeletedFalse(String department, Pageable pageable);

    // ── 自訂查詢（@Query 用 MongoDB JSON 語法）────────────────────

    /**
     * 關鍵字搜尋：在 username、email、displayName 中模糊比對
     * $regex 表示正則表達式，$options: "i" 表示不分大小寫
     * ?0 = 第一個方法參數
     */
    @Query("""
        {
          "deleted": false,
          "$or": [
            {"username":     {"$regex": ?0, "$options": "i"}},
            {"email":        {"$regex": ?0, "$options": "i"}},
            {"display_name": {"$regex": ?0, "$options": "i"}},
            {"department":   {"$regex": ?0, "$options": "i"}}
          ]
        }
        """)
    Page<Identity> searchByKeyword(String keyword, Pageable pageable);

    /**
     * 組合篩選：角色 + 狀態（都可選）
     */
    @Query("""
        {
          "deleted": false,
          "$and": [
            { "$or": [ {"role":   ?0}, {?1: { "$exists": false }} ] },
            { "$or": [ {"status": ?2}, {?3: { "$exists": false }} ] }
          ]
        }
        """)
    Page<Identity> findByFilters(Role role, Role roleNull,
                                  Status status, Status statusNull,
                                  Pageable pageable);

    // 統計各狀態人數（用於 dashboard）
    long countByStatusAndDeletedFalse(Status status);

    long countByRoleAndDeletedFalse(Role role);

    long countByDeletedFalse();
}
