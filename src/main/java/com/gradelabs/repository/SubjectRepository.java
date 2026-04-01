package com.gradelabs.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.gradelabs.entity.Subject;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class SubjectRepository {

    private final D1Client d1Client;

    public SubjectRepository(D1Client d1Client) {
        this.d1Client = d1Client;
    }

//    public Subject save(Subject subject) {
//        String sql = "INSERT INTO subjects (name, description) VALUES (?, ?)";
//        d1Client.executeQuery(sql, subject.getName(), subject.getDescription());
//        return subject;
//    }

//    public Subject save(Subject subject) {
//        String sql = "INSERT INTO subjects (name, description) VALUES (?, ?)";
//        d1Client.executeQuery(sql, subject.getName(), subject.getDescription());
//
//        // fetch last inserted ID
//        List<Map<String, Object>> rows = d1Client.executeQuery("SELECT last_insert_rowid() AS id");
//        subject.setId(((Number) rows.get(0).get("id")).longValue());
//        return subject;
//    }

    public Subject save(Subject subject) {
        String insertSql = "INSERT INTO subjects (name, description) VALUES (?, ?)";
        d1Client.executeQuery(insertSql, subject.getName(), subject.getDescription());

        // Get the generated ID
        String idSql = "SELECT last_insert_rowid() AS id";
        List<Map<String, Object>> rows = d1Client.executeQuery(idSql);
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> row = rows.get(0);
            Number idValue = (Number) row.get("id");
            if (idValue != null) {
                subject.setId(idValue.longValue());
            }
        }
        return subject;
    }

    public Optional<Subject> findById(Long id) {
        String sql = "SELECT * FROM subjects WHERE id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, id);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToSubject(rows.get(0)));
    }

    public List<Subject> findAll() {
        String sql = "SELECT * FROM subjects ORDER BY name";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql);
        List<Subject> subjects = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            subjects.add(mapToSubject(row));
        }
        return subjects;
    }

    public long count() {
        String sql = "SELECT COUNT(*) AS count FROM subjects";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql);

        if (rows.isEmpty()) return 0;

        Object value = rows.get(0).get("count");
        if (value == null) return 0;

        return ((Number) value).longValue();
    }

    private Subject mapToSubject(Map<String, Object> row) {
        Subject subject = new Subject();
        subject.setId(((Number) row.get("id")).longValue());
        subject.setName((String) row.get("name"));
        subject.setDescription((String) row.get("description"));
        return subject;
    }
}
