package com.gradelabs.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.gradelabs.dto.request.*;
import com.gradelabs.dto.response.*;
import com.gradelabs.entity.*;
import com.gradelabs.security.UserPrincipal;
import com.gradelabs.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller for SchoolAdmin – manages teachers, classes, attendance reports, events.
 * All endpoints require ROLE_SCHOOL_ADMIN.
 */
@RestController
@RequestMapping("/api/school-admin")
@PreAuthorize("hasRole('SCHOOL_ADMIN')")
public class SchoolAdminController {

    private final TeacherService teacherService;
    private final ClassService classService;
    private final StudentService studentService;
    private final AttendanceService attendanceService;
    private final EventService eventService;
    private final ExcelImportService excelImportService;

    public SchoolAdminController(TeacherService teacherService,
                                 ClassService classService,
                                 StudentService studentService,
                                 AttendanceService attendanceService,
                                 EventService eventService,
                                 ExcelImportService excelImportService) {
        this.teacherService = teacherService;
        this.classService = classService;
        this.studentService = studentService;
        this.attendanceService = attendanceService;
        this.eventService = eventService;
        this.excelImportService = excelImportService;
    }

    // ==================== Teacher Management ====================

    @GetMapping("/teachers")
    public ResponseEntity<List<TeacherResponse>> getAllTeachers(@AuthenticationPrincipal UserDetails userDetails) {
        Long schoolId = getSchoolIdFromUser(userDetails);
        List<Teacher> teachers = teacherService.getTeachersBySchool(schoolId);
        List<TeacherResponse> responses = teachers.stream()
                .map(this::convertTeacherToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/teachers")
    public ResponseEntity<TeacherResponse> addTeacher(@Valid @RequestBody TeacherRequest request,
                                                      @AuthenticationPrincipal UserDetails userDetails) {
        Long schoolId = getSchoolIdFromUser(userDetails);
        Teacher teacher = teacherService.addTeacher(request, schoolId);
        return new ResponseEntity<>(convertTeacherToResponse(teacher), HttpStatus.CREATED);
    }

    @PostMapping("/teachers/import")
    public ResponseEntity<String> importTeachers(@RequestParam("file") MultipartFile file,
                                                 @AuthenticationPrincipal UserDetails userDetails) {
        Long schoolId = getSchoolIdFromUser(userDetails);
        try {
            excelImportService.importTeachers(file, schoolId);
            return ResponseEntity.ok("Teachers imported successfully");
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Import failed: " + e.getMessage());
        }
    }

    @PutMapping("/teachers/{teacherId}")
    public ResponseEntity<TeacherResponse> updateTeacher(@PathVariable Long teacherId,
                                                         @Valid @RequestBody TeacherRequest request) {
        Teacher teacher = teacherService.updateTeacher(teacherId, request);
        return ResponseEntity.ok(convertTeacherToResponse(teacher));
    }

    @DeleteMapping("/teachers/{teacherId}")
    public ResponseEntity<Void> deleteTeacher(@PathVariable Long teacherId) {
        teacherService.deleteTeacher(teacherId);
        return ResponseEntity.noContent().build();
    }

    // ==================== Class Management ====================

    @GetMapping("/classes")
    public ResponseEntity<List<ClassResponse>> getAllClasses(@AuthenticationPrincipal UserDetails userDetails) {
        Long schoolId = getSchoolIdFromUser(userDetails);
        List<ClassEntity> classes = classService.getClassesBySchool(schoolId);
        List<ClassResponse> responses = classes.stream()
                .map(this::convertClassToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/classes")
    public ResponseEntity<ClassResponse> addClass(@Valid @RequestBody ClassRequest request,
                                                  @AuthenticationPrincipal UserDetails userDetails) {
        Long schoolId = getSchoolIdFromUser(userDetails);
        ClassEntity classEntity = classService.addClass(request, schoolId);
        return new ResponseEntity<>(convertClassToResponse(classEntity), HttpStatus.CREATED);
    }

    @PutMapping("/classes/{classId}")
    public ResponseEntity<ClassResponse> updateClass(@PathVariable Long classId,
                                                     @Valid @RequestBody ClassRequest request) {
        ClassEntity classEntity = classService.updateClass(classId, request);
        return ResponseEntity.ok(convertClassToResponse(classEntity));
    }

    @DeleteMapping("/classes/{classId}")
    public ResponseEntity<Void> deleteClass(@PathVariable Long classId) {
        classService.deleteClass(classId);
        return ResponseEntity.noContent().build();
    }

    // ==================== Student Management ====================

    @GetMapping("/students")
    public ResponseEntity<List<StudentResponse>> getStudents(@RequestParam(required = false) Long classId, @AuthenticationPrincipal UserDetails userDetails) throws JsonProcessingException {
        List<StudentResponse> students = studentService.getStudentsByClass(classId);
        return ResponseEntity.ok(students);
    }

    @PostMapping("/students/import")
    public ResponseEntity<String> importStudents(@RequestParam("file") MultipartFile file,
                                                 @AuthenticationPrincipal UserDetails userDetails) {
        Long schoolId = getSchoolIdFromUser(userDetails);
        try {
            excelImportService.importStudents(file, schoolId);
            return ResponseEntity.ok("Students imported successfully");
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Import failed: " + e.getMessage());
        }
    }

    // ==================== Attendance Reports ====================

    @GetMapping("/attendance/reports")
    public ResponseEntity<?> getAttendanceReports(@RequestParam(required = false) String role,
                                                  @RequestParam(required = false) Long classId,
                                                  @RequestParam(required = false) String month,
                                                  @AuthenticationPrincipal UserDetails userDetails) throws JsonProcessingException {
        Long schoolId = getSchoolIdFromUser(userDetails);
        if ("TEACHER".equalsIgnoreCase(role)) {
            return ResponseEntity.ok(attendanceService.getTeacherAttendanceReport(schoolId, month));
        } else {
            return ResponseEntity.ok(attendanceService.getStudentAttendanceReport(schoolId, classId, month));
        }
    }

    // ==================== Event Management ====================

    @PostMapping("/events")
    public ResponseEntity<EventResponse> createEvent(@Valid @RequestBody EventRequest request,
                                                     @AuthenticationPrincipal UserDetails userDetails) {
        Long adminId = ((UserPrincipal) userDetails).getId();
        Long schoolId = getSchoolIdFromUser(userDetails);
        Event event = eventService.createEvent(request, adminId, schoolId);
        return new ResponseEntity<>(convertEventToResponse(event), HttpStatus.CREATED);
    }

    @GetMapping("/events")
    public ResponseEntity<List<EventResponse>> getSchoolEvents(@AuthenticationPrincipal UserDetails userDetails) {
        Long schoolId = getSchoolIdFromUser(userDetails);
        List<EventResponse> events = eventService.getEventsBySchool(schoolId);
        return ResponseEntity.ok(events);
    }

    @PutMapping("/events/{eventId}/approve/{studentId}")
    public ResponseEntity<String> approveRegistration(@PathVariable Long eventId,
                                                      @PathVariable Long studentId) {
        eventService.approveRegistration(eventId, studentId);
        return ResponseEntity.ok("Registration approved");
    }

    // ==================== Helper Methods ====================

    private Long getSchoolIdFromUser(UserDetails userDetails) {
        if (userDetails instanceof UserPrincipal) {
            Long schoolId = ((UserPrincipal) userDetails).getSchoolId();
            if (schoolId == null) {
                throw new RuntimeException("School ID not associated with this user");
            }
            return schoolId;
        }
        throw new RuntimeException("User is not a UserPrincipal");
    }

    private TeacherResponse convertTeacherToResponse(Teacher teacher) {
        TeacherResponse response = new TeacherResponse();
        response.setId(teacher.getId());
        response.setUserId(teacher.getUserId());
        response.setSchoolId(teacher.getSchoolId());
        response.setSalary(teacher.getSalary());
        response.setSpecializationSubject(teacher.getSpecializationSubject());
        // Optionally fetch user details from UserRepository
        return response;
    }

    private ClassResponse convertClassToResponse(ClassEntity classEntity) {
        ClassResponse response = new ClassResponse();
        response.setId(classEntity.getId());
        response.setName(classEntity.getName());
        response.setSection(classEntity.getSection());
        response.setSchoolId(classEntity.getSchoolId());
        return response;
    }

    private StudentResponse convertStudentToResponse(Student student) {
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
        return response;
    }

    private EventResponse convertEventToResponse(Event event) {
        EventResponse response = new EventResponse();
        response.setId(event.getId());
        response.setTitle(event.getTitle());
        response.setDescription(event.getDescription());
        response.setType(event.getType());
        response.setStartDate(event.getStartDate());
        response.setEndDate(event.getEndDate());
        response.setMaxParticipants(event.getMaxParticipants());
        response.setRegisteredCount(eventService.getRegistrationCount(event.getId()));
        // Determine status based on dates
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(event.getStartDate())) {
            response.setStatus("UPCOMING");
        } else if (now.isAfter(event.getEndDate())) {
            response.setStatus("CLOSED");
        } else {
            response.setStatus("ONGOING");
        }
        return response;
    }
}