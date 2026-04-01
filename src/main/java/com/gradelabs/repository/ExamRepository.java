package com.gradelabs.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.gradelabs.entity.Exam;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ExamRepository {

    private final D1Client d1Client;

    public ExamRepository(D1Client d1Client) {
        this.d1Client = d1Client;
    }

    public Exam save(Exam exam) {
        String sql = "INSERT INTO exams (name, class_id, subject_id, date) VALUES (?, ?, ?, ?)";
        d1Client.executeQuery(sql,
                exam.getName(),
                exam.getClassId(),
                exam.getSubjectId(),
                exam.getDate());
        return exam;
    }

    public Optional<Exam> findById(Long id) {
        String sql = "SELECT * FROM exams WHERE id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, id);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToExam(rows.get(0)));
    }

    public List<Exam> findByClassId(Long classId) {
        String sql = "SELECT * FROM exams WHERE class_id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, classId);
        List<Exam> exams = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            exams.add(mapToExam(row));
        }
        return exams;
    }

    public List<Exam> findBySubjectId(Long subjectId) {
        String sql = "SELECT * FROM exams WHERE subject_id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, subjectId);
        List<Exam> exams = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            exams.add(mapToExam(row));
        }
        return exams;
    }

    private Exam mapToExam(Map<String, Object> row) {
        Exam exam = new Exam();
        exam.setId(((Number) row.get("id")).longValue());
        exam.setName((String) row.get("name"));
        exam.setClassId(((Number) row.get("class_id")).longValue());
        exam.setSubjectId(((Number) row.get("subject_id")).longValue());
        exam.setDate(LocalDate.parse(row.get("date").toString()));
        return exam;
    }
}