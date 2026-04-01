package com.gradelabs.repository;

import com.gradelabs.entity.PasswordResetToken;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class PasswordResetTokenRepository {

    private final D1Client d1Client;

    public PasswordResetTokenRepository(D1Client d1Client) {
        this.d1Client = d1Client;
    }

    public PasswordResetToken save(PasswordResetToken token) {
        String sql = "INSERT INTO password_reset_tokens (user_id, token, expiry_date, used) VALUES (?, ?, ?, ?)";
        d1Client.executeQuery(sql,
                token.getUserId(),
                token.getToken(),
                token.getExpiryDate(),
                token.isUsed());
        return token;
    }

    public Optional<PasswordResetToken> findByToken(String token) {
        String sql = "SELECT * FROM password_reset_tokens WHERE token = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, token);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToToken(rows.get(0)));
    }

    public void updateUsedStatus(Long id, boolean used) {
        String sql = "UPDATE password_reset_tokens SET used = ? WHERE id = ?";
        d1Client.executeQuery(sql, used, id);
    }

    public void deleteExpiredTokens() {
        String sql = "DELETE FROM password_reset_tokens WHERE expiry_date < ?";
        d1Client.executeQuery(sql, LocalDateTime.now());
    }

    private PasswordResetToken mapToToken(Map<String, Object> row) {
        PasswordResetToken token = new PasswordResetToken();
        token.setId(((Number) row.get("id")).longValue());
        token.setUserId(((Number) row.get("user_id")).longValue());
        token.setToken((String) row.get("token"));
        token.setExpiryDate(LocalDateTime.parse(row.get("expiry_date").toString()));
        token.setUsed((Boolean) row.get("used"));
        return token;
    }
}