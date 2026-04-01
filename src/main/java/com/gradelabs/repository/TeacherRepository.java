package com.gradelabs.repository;

import com.gradelabs.entity.Teacher;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class TeacherRepository {

    private final D1Client d1Client;

    public TeacherRepository(D1Client d1Client) {
        this.d1Client = d1Client;
    }

    public Teacher save(Teacher teacher) {
        String sql = "INSERT INTO teachers (user_id, school_id, salary, specialization_subject) VALUES (?, ?, ?, ?)";
        d1Client.executeQuery(sql,
                teacher.getUserId(),
                teacher.getSchoolId(),
                teacher.getSalary(),
                teacher.getSpecializationSubject());
        return teacher;
    }

    public Optional<Teacher> findById(Long id) {
        String sql = "SELECT * FROM teachers WHERE id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, id);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToTeacher(rows.get(0)));
    }

    public Optional<Teacher> findByUserId(Long userId) {
        String sql = "SELECT * FROM teachers WHERE user_id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, userId);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToTeacher(rows.get(0)));
    }

    public List<Teacher> findBySchoolId(Long schoolId) {
        String sql = "SELECT * FROM teachers WHERE school_id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, schoolId);
        List<Teacher> teachers = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            teachers.add(mapToTeacher(row));
        }
        return teachers;
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM teachers WHERE id = ?";
        d1Client.executeQuery(sql, id);
    }

    private Teacher mapToTeacher(Map<String, Object> row) {
        Teacher teacher = new Teacher();
        teacher.setId(((Number) row.get("id")).longValue());
        teacher.setUserId(((Number) row.get("user_id")).longValue());
        teacher.setSchoolId(((Number) row.get("school_id")).longValue());
        teacher.setSalary(row.get("salary") != null ? new java.math.BigDecimal(row.get("salary").toString()) : null);
        teacher.setSpecializationSubject((String) row.get("specialization_subject"));
        return teacher;
    }
}