package com.gradelabs.repository;

import com.gradelabs.entity.Mark;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class MarkRepository {

    private final D1Client d1Client;

    public MarkRepository(D1Client d1Client) {
        this.d1Client = d1Client;
    }

    public Mark save(Mark mark) {
        String sql = "INSERT INTO marks (student_id, exam_id, chapter_id, marks_obtained, max_marks) VALUES (?, ?, ?, ?, ?)";
        d1Client.executeQuery(sql,
                mark.getStudentId(),
                mark.getExamId(),
                mark.getChapterId(),
                mark.getMarksObtained(),
                mark.getMaxMarks());
        return mark;
    }

    public Optional<Mark> findById(Long id) {
        String sql = "SELECT * FROM marks WHERE id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, id);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToMark(rows.get(0)));
    }

    public List<Mark> findByStudentId(Long studentId) {
        String sql = "SELECT * FROM marks WHERE student_id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, studentId);
        List<Mark> marks = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            marks.add(mapToMark(row));
        }
        return marks;
    }

    public List<Mark> findByStudentAndExam(Long studentId, Long examId) {
        String sql = "SELECT * FROM marks WHERE student_id = ? AND exam_id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, studentId, examId);
        List<Mark> marks = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            marks.add(mapToMark(row));
        }
        return marks;
    }

    public List<Mark> findLatestMarksByStudent(Long studentId) {
        // Assuming we want the most recent exam per subject – simplified version
        String sql = "SELECT m.* FROM marks m " +
                "JOIN exams e ON m.exam_id = e.id " +
                "WHERE m.student_id = ? " +
                "GROUP BY e.subject_id " +
                "ORDER BY e.date DESC";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, studentId);
        List<Mark> marks = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            marks.add(mapToMark(row));
        }
        return marks;
    }

    public List<Mark> findLowScoringMarks(Long studentId, int thresholdPercent) {
        String sql = "SELECT * FROM marks WHERE student_id = ? AND (marks_obtained / max_marks) * 100 < ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, studentId, thresholdPercent);
        List<Mark> marks = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            marks.add(mapToMark(row));
        }
        return marks;
    }

    private Mark mapToMark(Map<String, Object> row) {
        Mark mark = new Mark();
        mark.setId(((Number) row.get("id")).longValue());
        mark.setStudentId(((Number) row.get("student_id")).longValue());
        mark.setExamId(((Number) row.get("exam_id")).longValue());
        if (row.get("chapter_id") != null) {
            mark.setChapterId(((Number) row.get("chapter_id")).longValue());
        }
        mark.setMarksObtained(new BigDecimal(row.get("marks_obtained").toString()));
        mark.setMaxMarks(new BigDecimal(row.get("max_marks").toString()));
        return mark;
    }
}