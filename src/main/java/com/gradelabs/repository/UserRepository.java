package com.gradelabs.repository;

import com.gradelabs.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
@Slf4j
public class UserRepository {

    private final D1Client d1Client;

    public UserRepository(D1Client d1Client) {
        this.d1Client = d1Client;
    }

    private static final DateTimeFormatter SQLITE_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public User save(User user) {
        String sql = "INSERT INTO users (email, password, first_name, last_name, role, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
        d1Client.executeQuery(sql,
                user.getEmail(),
                user.getPassword(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole(),
                user.getCreatedAt() != null ? user.getCreatedAt().format(SQLITE_DATE_FORMAT) : null,
                user.getUpdatedAt() != null ? user.getUpdatedAt().format(SQLITE_DATE_FORMAT) : null);
        String idSql = "SELECT last_insert_rowid() AS id";
        List<Map<String, Object>> rows = d1Client.executeQuery(idSql);
        if (!rows.isEmpty() && rows.get(0).get("id") != null) {
            user.setId(((Number) rows.get(0).get("id")).longValue());
        }
        return user;
    }

//    public User save(User user) {
//        String sql = "INSERT INTO users (email, password, first_name, last_name, role, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
//        d1Client.executeQuery(sql,
//                user.getEmail(),
//                user.getPassword(),
//                user.getFirstName(),
//                user.getLastName(),
//                user.getRole(),
//                LocalDateTime.now(),
//                LocalDateTime.now());
//        // Retrieve generated ID (if needed)
//        String idSql = "SELECT last_insert_rowid() AS id";
//        List<Map<String, Object>> rows = d1Client.executeQuery(idSql);
//        if (!rows.isEmpty() && rows.get(0).get("id") != null) {
//            user.setId(((Number) rows.get(0).get("id")).longValue());
//        }
//        return user;
//    }

    public Optional<User> findById(Long id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, id);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToUser(rows.get(0)));
    }

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, email);
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        Map<String, Object> row = rows.get(0);
        // If the email column is null, treat as no result
        if (row.get("email") == null) {
            return Optional.empty();
        }
        return Optional.of(mapToUser(row));
    }

    public List<User> findAll() {
        String sql = "SELECT * FROM users ORDER BY id";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql);
        return rows.stream().map(this::mapToUser).toList();
    }

    public void updatePassword(Long userId, String newPassword) {
        String sql = "UPDATE users SET password = ?, updated_at = ? WHERE id = ?";
        d1Client.executeQuery(sql, newPassword, LocalDateTime.now(), userId);
    }

    // ✅ ADD MISSING deleteById METHOD
    public void deleteById(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";
        d1Client.executeQuery(sql, id);
    }

    public long count() {
        String sql = "SELECT COUNT(*) as count FROM users";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql);
        if (rows.isEmpty()) return 0;
        Object countObj = rows.get(0).get("count");
        return countObj != null ? ((Number) countObj).longValue() : 0;
    }

    private User mapToUser(Map<String, Object> row) {
        System.out.println("email 3: " + row);
        User user = new User();
        user.setId(row.get("id") != null ? ((Number) row.get("id")).longValue() : null);
        user.setEmail((String) row.get("email"));
        user.setPassword((String) row.get("password"));
        user.setFirstName((String) row.get("first_name"));
        user.setLastName((String) row.get("last_name"));
        user.setRole((String) row.get("role"));
        try {
            if (row.get("created_at") != null) {
                String createdAtStr = row.get("created_at").toString();
                user.setCreatedAt(LocalDateTime.parse(createdAtStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            }
            if (row.get("updated_at") != null) {
                String updatedAtStr = row.get("updated_at").toString();
                user.setUpdatedAt(LocalDateTime.parse(updatedAtStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            }
        } catch (Exception e) {
            log.warn("Failed to parse date: {}", e.getMessage());
        }
        return user;
    }
}