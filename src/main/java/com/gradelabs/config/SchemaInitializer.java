package com.gradelabs.config;

import com.gradelabs.repository.D1Client;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.annotation.Order;

@Configuration
public class SchemaInitializer {

    @Bean
    @Order(1) // Ensure this runs first
    ApplicationRunner loadSchema(D1Client d1Client) {
        return args -> {
            // 1. Create tables
            var resource = new ClassPathResource("db/schema.sql");
            String schema = new String(resource.getInputStream().readAllBytes());
            // Split on semicolon, but keep statements that may contain semicolons inside strings – simple split is OK for DDL
            String[] statements = schema.split(";");
            for (String sql : statements) {
                String trimmed = sql.trim();
                if (trimmed.isEmpty()) continue;
                try {
                    d1Client.executeSchemaStatement(trimmed);
                    System.out.println("✓ Executed: " + trimmed.substring(0, Math.min(60, trimmed.length())) + "...");
                } catch (Exception e) {
                    System.err.println("✗ Failed: " + trimmed);
                    e.printStackTrace();
                    throw new RuntimeException("Schema initialization failed", e);
                }
            }

            // 2. Insert admin user if not exists (BCrypt hash of "admin123")
            try {
                String checkAdmin = "SELECT 1 FROM users WHERE email = 'admin@gradelabs.com' LIMIT 1";
                d1Client.executeQuery(checkAdmin);
                System.out.println("Admin user already exists.");
            } catch (Exception e) {
                String insertAdmin = "INSERT INTO users (email, password, first_name, last_name, role, created_at, updated_at) " +
                        "VALUES ('admin@gradelabs.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5E1M9wFqFqG1e5rXj5Xj5Xe', 'Super', 'Admin', 'GRADELABS_ADMIN', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";
                d1Client.executeQuery(insertAdmin);
                System.out.println("Admin user created.");
            }
        };
    }
}