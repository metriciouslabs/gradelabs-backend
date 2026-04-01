package com.gradelabs.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.gradelabs.dto.request.AttendanceRequest;
import com.gradelabs.entity.Attendance;
import com.gradelabs.repository.AttendanceRepository;
import com.gradelabs.repository.StudentRepository;
import com.gradelabs.repository.TeacherRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;

    public AttendanceService(AttendanceRepository attendanceRepository,
                             StudentRepository studentRepository,
                             TeacherRepository teacherRepository) {
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
    }

    public void markStudentAttendance(AttendanceRequest request, Long teacherId) throws JsonProcessingException {
        Attendance attendance = new Attendance();
        attendance.setStudentId(request.getStudentId());
        attendance.setTeacherId(teacherId);
        attendance.setDate(request.getDate());
        attendance.setStatus(request.getStatus());
        attendanceRepository.save(attendance);
    }

    public void batchInsertAttendance(List<Attendance> attendances) throws JsonProcessingException {
        for (Attendance attendance : attendances) {
            attendanceRepository.save(attendance);
        }
    }

    public List<Attendance> getStudentAttendance(Long studentId, YearMonth month) throws JsonProcessingException {
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        return attendanceRepository.findByStudentIdAndDateRange(studentId, start, end);
    }

    public List<Attendance> getTeacherAttendance(Long teacherId, YearMonth month) throws JsonProcessingException {
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        return attendanceRepository.findByTeacherIdAndDateRange(teacherId, start, end);
    }

    public Map<String, Object> getStudentAttendanceReport(Long schoolId, Long classId, String month) throws JsonProcessingException {
        List<Attendance> attendances = attendanceRepository.findBySchoolAndMonth(schoolId, month, "STUDENT");
        Map<String, Object> report = new HashMap<>();
        report.put("totalRecords", attendances.size());
        // Additional aggregation can be added here (e.g., present percentage per student)
        return report;
    }

    public Map<String, Object> getTeacherAttendanceReport(Long schoolId, String month) throws JsonProcessingException {
        List<Attendance> attendances = attendanceRepository.findBySchoolAndMonth(schoolId, month, "TEACHER");
        Map<String, Object> report = new HashMap<>();
        report.put("totalRecords", attendances.size());
        return report;
    }

    public void markTeacherAttendance(Long teacherId, LocalDate date, String status) throws JsonProcessingException {
        Attendance attendance = new Attendance();
        attendance.setTeacherId(teacherId);
        attendance.setDate(date);
        attendance.setStatus(status);
        attendanceRepository.save(attendance);
    }
}