package com.gradelabs.service;

import com.gradelabs.dto.request.StudentRequest;
import com.gradelabs.dto.response.StudentResponse;
import com.gradelabs.entity.Attendance;
import com.gradelabs.entity.Mark;
import com.gradelabs.entity.Student;
import com.gradelabs.entity.User;
import com.gradelabs.repository.AttendanceRepository;
import com.gradelabs.repository.MarkRepository;
import com.gradelabs.repository.StudentRepository;
import com.gradelabs.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final MarkRepository markRepository;
    private final AttendanceRepository attendanceRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository,
                          UserRepository userRepository,
                          MarkRepository markRepository,
                          AttendanceRepository attendanceRepository,
                          PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.markRepository = markRepository;
        this.attendanceRepository = attendanceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Student getStudentByUserId(Long userId) {
        return studentRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Student not found for user id: " + userId));
    }

    public Map<String, Object> getMarksheet(Long studentId) {
        List<Mark> marks = markRepository.findByStudentId(studentId);
        // Group by exam/class
        Map<String, Object> marksheet = new HashMap<>();
        marksheet.put("studentId", studentId);
        marksheet.put("marks", marks);
        return marksheet;
    }

    public List<Attendance> getAttendance(Long studentId, YearMonth month) {
        return attendanceRepository.findByStudentIdAndDateRange(studentId, month.atDay(1), month.atEndOfMonth());
    }

    public Map<String, Object> getFeesStatus(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        Map<String, Object> fees = new HashMap<>();
        fees.put("paid", student.getFeesPaid());
        fees.put("total", student.getFeesTotal());
        fees.put("due", student.getFeesTotal().subtract(student.getFeesPaid()));
        return fees;
    }

    public Student addStudent(StudentRequest request, Long schoolId) {
        // 1. Create User
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));  // ✅ encode here
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setRole("STUDENT");
        userRepository.save(user);

        // 2. Create Student entity
        Student student = new Student();
        student.setUserId(user.getId());
        student.setRollNumber(request.getRollNumber());
        student.setFatherName(request.getFatherName());
        student.setMotherName(request.getMotherName());
        student.setParentContact(request.getParentContact());
        student.setParentEmail(request.getParentEmail());
        student.setClassId(request.getClassId());
        student.setFeesPaid(request.getFeesPaid());
        student.setFeesTotal(request.getFeesTotal());
        return studentRepository.save(student);
    }

    public List<StudentResponse> getStudentsByClass(Long classId) {
        List<Student> students = studentRepository.findByClassId(classId);
        return students.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    public List<StudentResponse> getStudentsBySchool(Long schoolId) {
        List<Student> students = studentRepository.findBySchoolId(schoolId);
        return students.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    private StudentResponse convertToResponse(Student student) {
        User user = userRepository.findById(student.getUserId()).orElse(null);
        StudentResponse response = new StudentResponse();
        response.setId(student.getId());
        response.setUserId(student.getUserId());
        response.setRollNumber(student.getRollNumber());
        response.setFatherName(student.getFatherName());
        response.setMotherName(student.getMotherName());
        response.setParentContact(student.getParentContact());
        response.setParentEmail(student.getParentEmail());
        response.setClassId(student.getClassId());
        response.setFeesPaid(student.getFeesPaid());
        response.setFeesTotal(student.getFeesTotal());
        if (user != null) {
            response.setFirstName(user.getFirstName());
            response.setLastName(user.getLastName());
            response.setEmail(user.getEmail());
        }
        return response;
    }
}