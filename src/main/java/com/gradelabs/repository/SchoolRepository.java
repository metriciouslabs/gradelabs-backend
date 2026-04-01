package com.gradelabs.repository;

import com.gradelabs.entity.School;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class SchoolRepository {

    private final D1Client d1Client;

    public SchoolRepository(D1Client d1Client) {
        this.d1Client = d1Client;
    }

    public School save(School school) {
        String sql = "INSERT INTO schools (name, email, password, principal_name, address, registration_id, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        d1Client.executeQuery(sql,
                school.getName(),
                school.getEmail(),
                school.getPassword(),
                school.getPrincipalName(),
                school.getAddress(),
                school.getRegistrationId(),
                LocalDateTime.now(),
                LocalDateTime.now());
        return school;
    }

    public Optional<School> findById(Long id) {
        String sql = "SELECT * FROM schools WHERE id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, id);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToSchool(rows.get(0)));
    }

    public Optional<School> findByEmail(String email) {
        String sql = "SELECT * FROM schools WHERE email = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, email);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToSchool(rows.get(0)));
    }

    public List<School> findAll() {
        String sql = "SELECT * FROM schools ORDER BY name";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql);
        List<School> schools = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            schools.add(mapToSchool(row));
        }
        return schools;
    }

    public void update(School school) {
        String sql = "UPDATE schools SET name = ?, email = ?, password = ?, principal_name = ?, address = ?, registration_id = ?, updated_at = ? WHERE id = ?";
        d1Client.executeQuery(sql,
                school.getName(),
                school.getEmail(),
                school.getPassword(),
                school.getPrincipalName(),
                school.getAddress(),
                school.getRegistrationId(),
                LocalDateTime.now(),
                school.getId());
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM schools WHERE id = ?";
        d1Client.executeQuery(sql, id);
    }

    public long count() {
        String sql = "SELECT COUNT(*) as count FROM schools";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql);
        if (rows.isEmpty()) return 0;
        return (long) rows.get(0).get("count");
    }

    private School mapToSchool(Map<String, Object> row) {
        School school = new School();
        school.setId(((Number) row.get("id")).longValue());
        school.setName((String) row.get("name"));
        school.setEmail((String) row.get("email"));
        school.setPassword((String) row.get("password"));
        school.setPrincipalName((String) row.get("principal_name"));
        school.setAddress((String) row.get("address"));
        school.setRegistrationId((String) row.get("registration_id"));
        school.setCreatedAt(LocalDateTime.parse(row.get("created_at").toString()));
        school.setUpdatedAt(LocalDateTime.parse(row.get("updated_at").toString()));
        return school;
    }
}