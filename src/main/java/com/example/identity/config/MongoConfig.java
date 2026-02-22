package com.example.identity.config;

import com.example.identity.document.Identity;
import com.example.identity.enums.Role;
import com.example.identity.enums.Status;
import com.example.identity.repository.IdentityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.IndexOperations;

import java.util.List;

/**
 * MongoDB 配置 + 資料初始化
 *
 * CommandLineRunner：應用啟動完成後執行（適合 seed data）
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class MongoConfig {

    private final MongoTemplate mongoTemplate;

    /**
     * 確保索引存在（Spring Boot 4 預設不自動建立索引，需要手動建）
     */
    @Bean
    public CommandLineRunner ensureIndexes() {
        return args -> {
            IndexOperations indexOps = mongoTemplate.indexOps("identities");

            indexOps.createIndex(new Index().on("username", Sort.Direction.ASC).unique().sparse());
            indexOps.createIndex(new Index().on("email",    Sort.Direction.ASC).unique().sparse());
            indexOps.createIndex(new Index().on("role",     Sort.Direction.ASC));
            indexOps.createIndex(new Index().on("status",   Sort.Direction.ASC));
            indexOps.createIndex(new Index().on("deleted",  Sort.Direction.ASC));

            log.info("✅ MongoDB 索引確認完成");
        };
    }

    /**
     * Seed Data：初次啟動時寫入示範資料
     */
    @Bean
    public CommandLineRunner seedData(IdentityRepository repo) {
        return args -> {
            if (repo.countByDeletedFalse() > 0) {
                log.info("📦 資料庫已有資料，跳過 Seed");
                return;
            }

            log.info("🌱 初始化示範資料...");

            List<Identity> seeds = List.of(
                makeSeed("super_admin",  "super@company.com",  "超級管理員",  "IT",     "CTO",    Role.SUPER_ADMIN, Status.ACTIVE),
                makeSeed("admin_alice",  "alice@company.com",  "Alice Chen",  "HR",     "HR 主管",Role.ADMIN,       Status.ACTIVE),
                makeSeed("manager_bob",  "bob@company.com",    "Bob Wang",    "Sales",  "業務主管",Role.MANAGER,     Status.ACTIVE),
                makeSeed("staff_carol",  "carol@company.com",  "Carol Lin",   "Sales",  "業務專員",Role.STAFF,       Status.ACTIVE),
                makeSeed("staff_dave",   "dave@company.com",   "Dave Wu",     "IT",     "工程師",  Role.STAFF,       Status.ACTIVE),
                makeSeed("staff_eve",    "eve@company.com",    "Eve Huang",   "IT",     "工程師",  Role.STAFF,       Status.PENDING),
                makeSeed("guest_frank",  "frank@external.com", "Frank Liu",   null,     "訪客",    Role.GUEST,       Status.ACTIVE),
                makeSeed("staff_grace",  "grace@company.com",  "Grace Tsai",  "Finance","會計",    Role.STAFF,       Status.SUSPENDED)
            );

            repo.saveAll(seeds);
            log.info("✅ 已寫入 {} 筆示範資料", seeds.size());
        };
    }

    private Identity makeSeed(String username, String email, String displayName,
                               String department, String title, Role role, Status status) {
        Identity i = new Identity();
        i.setUsername(username);
        i.setEmail(email);
        i.setDisplayName(displayName);
        i.setDepartment(department);
        i.setTitle(title);
        i.setRole(role);
        i.setStatus(status);
        i.setDeleted(false);
        return i;
    }
}
