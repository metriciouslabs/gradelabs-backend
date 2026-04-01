package com.gradelabs.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.gradelabs.entity.Attendance;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class AttendanceRepository {

    private final D1Client d1Client;

    public AttendanceRepository(D1Client d1Client) {
        this.d1Client = d1Client;
    }

    public Attendance save(Attendance attendance)  {
        String sql = "INSERT INTO attendance (student_id, teacher_id, date, status) VALUES (?, ?, ?, ?)";
        d1Client.executeQuery(sql,
                attendance.getStudentId(),
                attendance.getTeacherId(),
                attendance.getDate(),
                attendance.getStatus());
        return attendance;
    }

    public void batchInsert(List<Attendance> attendances)  {
        for (Attendance attendance : attendances) {
            save(attendance);
        }
    }

    public Optional<Attendance> findById(Long id)  {
        String sql = "SELECT * FROM attendance WHERE id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, id);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToAttendance(rows.get(0)));
    }

    public List<Attendance> findByStudentIdAndDateRange(Long studentId, LocalDate startDate, LocalDate endDate)  {
        String sql = "SELECT * FROM attendance WHERE student_id = ? AND date BETWEEN ? AND ? ORDER BY date";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, studentId, startDate, endDate);
        List<Attendance> attendances = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            attendances.add(mapToAttendance(row));
        }
        return attendances;
    }

    public List<Attendance> findByTeacherIdAndDateRange(Long teacherId, LocalDate startDate, LocalDate endDate)  {
        String sql = "SELECT * FROM attendance WHERE teacher_id = ? AND date BETWEEN ? AND ? ORDER BY date";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, teacherId, startDate, endDate);
        List<Attendance> attendances = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            attendances.add(mapToAttendance(row));
        }
        return attendances;
    }

    public List<Attendance> findBySchoolAndMonth(Long schoolId, String month, String role)  {
        // role = 'STUDENT' or 'TEACHER'
        String column = "STUDENT".equalsIgnoreCase(role) ? "student_id" : "teacher_id";
        String sql = "SELECT a.* FROM attendance a " +
                "JOIN students s ON a.student_id = s.id " +
                "JOIN classes c ON s.class_id = c.id " +
                "WHERE c.school_id = ? AND strftime('%Y-%m', a.date) = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, schoolId, month);
        List<Attendance> attendances = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            attendances.add(mapToAttendance(row));
        }
        return attendances;
    }

    public void deleteByStudentIdAndDate(Long studentId, LocalDate date)  {
        String sql = "DELETE FROM attendance WHERE student_id = ? AND date = ?";
        d1Client.executeQuery(sql, studentId, date);
    }

    private Attendance mapToAttendance(Map<String, Object> row) {
        Attendance attendance = new Attendance();
        attendance.setId(((Number) row.get("id")).longValue());
        if (row.get("student_id") != null) {
            attendance.setStudentId(((Number) row.get("student_id")).longValue());
        }
        if (row.get("teacher_id") != null) {
            attendance.setTeacherId(((Number) row.get("teacher_id")).longValue());
        }
        attendance.setDate(LocalDate.parse(row.get("date").toString()));
        attendance.setStatus((String) row.get("status"));
        return attendance;
    }
}