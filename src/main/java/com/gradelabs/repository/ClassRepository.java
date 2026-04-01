package com.gradelabs.repository;

import com.gradelabs.entity.ClassEntity;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ClassRepository {

    private final D1Client d1Client;

    public ClassRepository(D1Client d1Client) {
        this.d1Client = d1Client;
    }

    public ClassEntity save(ClassEntity classEntity) {
        String sql = "INSERT INTO classes (school_id, name, section) VALUES (?, ?, ?)";
        d1Client.executeQuery(sql,
                classEntity.getSchoolId(),
                classEntity.getName(),
                classEntity.getSection());
        return classEntity;
    }

    public Optional<ClassEntity> findById(Long id) {
        String sql = "SELECT * FROM classes WHERE id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, id);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToClass(rows.get(0)));
    }

    public List<ClassEntity> findBySchoolId(Long schoolId) {
        String sql = "SELECT * FROM classes WHERE school_id = ? ORDER BY name, section";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, schoolId);
        List<ClassEntity> classes = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            classes.add(mapToClass(row));
        }
        return classes;
    }

    public List<ClassEntity> findBySchoolIdAndName(Long schoolId, String name) {
        String sql = "SELECT * FROM classes WHERE school_id = ? AND name = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, schoolId, name);
        List<ClassEntity> classes = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            classes.add(mapToClass(row));
        }
        return classes;
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM classes WHERE id = ?";
        d1Client.executeQuery(sql, id);
    }

    private ClassEntity mapToClass(Map<String, Object> row) {
        ClassEntity classEntity = new ClassEntity();
        classEntity.setId(((Number) row.get("id")).longValue());
        classEntity.setSchoolId(((Number) row.get("school_id")).longValue());
        classEntity.setName((String) row.get("name"));
        classEntity.setSection((String) row.get("section"));
        return classEntity;
    }
}