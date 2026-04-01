package com.gradelabs.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.gradelabs.entity.User;
import lombok.SneakyThrows;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class UserRepository {

    private final D1Client d1Client;

    public UserRepository(D1Client d1Client) {
        this.d1Client = d1Client;
    }

    public User save(User user) {
        String sql = "INSERT INTO users (email, password, first_name, last_name, role, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
        d1Client.executeQuery(sql,
                user.getEmail(),
                user.getPassword(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole(),
                LocalDateTime.now(),
                LocalDateTime.now());
        return user;
    }

    public Optional<User> findById(Long id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, id);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToUser(rows.get(0)));
    }

    @SneakyThrows
    public Optional<User> findByEmail(String email){
        String sql = "SELECT * FROM users WHERE email = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, email);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToUser(rows.get(0)));
    }

    public List<User> findAll() {
        String sql = "SELECT * FROM users ORDER BY id";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql);
        List<User> users = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            users.add(mapToUser(row));
        }
        return users;
    }

    public void updatePassword(Long userId, String newPassword) {
        String sql = "UPDATE users SET password = ?, updated_at = ? WHERE id = ?";
        d1Client.executeQuery(sql, newPassword, LocalDateTime.now(), userId);
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";
        d1Client.executeQuery(sql, id);
    }

    public long count() {
        String sql = "SELECT COUNT(*) as count FROM users";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql);
        if (rows.isEmpty()) return 0;
        return (long) rows.get(0).get("count");
    }

    private User mapToUser(Map<String, Object> row) {
        User user = new User();
        user.setId(((Number) row.get("id")).longValue());
        user.setEmail((String) row.get("email"));
        user.setPassword((String) row.get("password"));
        user.setFirstName((String) row.get("first_name"));
        user.setLastName((String) row.get("last_name"));
        user.setRole((String) row.get("role"));
        user.setCreatedAt(LocalDateTime.parse(row.get("created_at").toString()));
        user.setUpdatedAt(LocalDateTime.parse(row.get("updated_at").toString()));
        return user;
    }
}