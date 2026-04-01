package com.gradelabs.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.gradelabs.entity.Student;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class StudentRepository {

    private final D1Client d1Client;

    public StudentRepository(D1Client d1Client) {
        this.d1Client = d1Client;
    }

    public Student save(Student student) {
        String sql = "INSERT INTO students (user_id, roll_number, father_name, mother_name, parent_contact, parent_email, class_id, fees_paid, fees_total) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        d1Client.executeQuery(sql,
                student.getUserId(),
                student.getRollNumber(),
                student.getFatherName(),
                student.getMotherName(),
                student.getParentContact(),
                student.getParentEmail(),
                student.getClassId(),
                student.getFeesPaid(),
                student.getFeesTotal());
        return student;
    }

    public Optional<Student> findById(Long id) {
        String sql = "SELECT * FROM students WHERE id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, id);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToStudent(rows.get(0)));
    }

    public Optional<Student> findByUserId(Long userId) {
        String sql = "SELECT * FROM students WHERE user_id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, userId);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToStudent(rows.get(0)));
    }

    public List<Student> findByClassId(Long classId) {
        String sql = "SELECT * FROM students WHERE class_id = ? ORDER BY roll_number";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, classId);
        List<Student> students = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            students.add(mapToStudent(row));
        }
        return students;
    }

    public List<Student> findBySchoolId(Long schoolId) {
        String sql = "SELECT s.* FROM students s JOIN classes c ON s.class_id = c.id WHERE c.school_id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, schoolId);
        List<Student> students = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            students.add(mapToStudent(row));
        }
        return students;
    }

    public void updateFees(Long studentId, BigDecimal feesPaid) {
        String sql = "UPDATE students SET fees_paid = ? WHERE id = ?";
        d1Client.executeQuery(sql, feesPaid, studentId);
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM students WHERE id = ?";
        d1Client.executeQuery(sql, id);
    }

    private Student mapToStudent(Map<String, Object> row) {
        Student student = new Student();
        student.setId(((Number) row.get("id")).longValue());
        student.setUserId(((Number) row.get("user_id")).longValue());
        student.setRollNumber((String) row.get("roll_number"));
        student.setFatherName((String) row.get("father_name"));
        student.setMotherName((String) row.get("mother_name"));
        student.setParentContact((String) row.get("parent_contact"));
        student.setParentEmail((String) row.get("parent_email"));
        student.setClassId(((Number) row.get("class_id")).longValue());
        student.setFeesPaid(new BigDecimal(row.get("fees_paid").toString()));
        student.setFeesTotal(new BigDecimal(row.get("fees_total").toString()));
        return student;
    }
}