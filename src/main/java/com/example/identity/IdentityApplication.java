package com.example.identity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

/**
 * @EnableMongoAuditing — 啟用 MongoDB 審計功能
 * 讓 @CreatedDate / @LastModifiedDate 自動填入時間戳記
 */
@SpringBootApplication
@EnableMongoAuditing
public class IdentityApplication {
    public static void main(String[] args) {
        SpringApplication.run(IdentityApplication.class, args);
        System.out.println("""
                ╔══════════════════════════════════════╗
                ║  🚀 Identity Management API 啟動成功  ║
                ║  http://localhost:8080/api/identities ║
                ╚══════════════════════════════════════╝
                """);
    }
}
