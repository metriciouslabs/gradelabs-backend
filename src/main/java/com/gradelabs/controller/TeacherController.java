package com.gradelabs.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.gradelabs.dto.request.AttendanceRequest;
import com.gradelabs.dto.request.MarkRequest;
import com.gradelabs.security.UserPrincipal;
import com.gradelabs.service.AttendanceService;
import com.gradelabs.service.ExcelImportService;
import com.gradelabs.service.MarkService;
import com.gradelabs.service.SalaryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.YearMonth;

@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    private final AttendanceService attendanceService;
    private final MarkService markService;
    private final ExcelImportService excelImportService;
    private final SalaryService salaryService;

    public TeacherController(AttendanceService attendanceService,
                             MarkService markService,
                             ExcelImportService excelImportService,
                             SalaryService salaryService) {
        this.attendanceService = attendanceService;
        this.markService = markService;
        this.excelImportService = excelImportService;
        this.salaryService = salaryService;
    }

    @PostMapping("/attendance")
    public ResponseEntity<String> markAttendance(@RequestBody AttendanceRequest request,
                                                 @AuthenticationPrincipal UserDetails userDetails) throws JsonProcessingException {
        Long teacherId = ((UserPrincipal) userDetails).getId();
        attendanceService.markStudentAttendance(request, teacherId);
        return ResponseEntity.ok("Attendance marked");
    }

    @PostMapping("/attendance/import")
    public ResponseEntity<String> importAttendance(@RequestParam("file") MultipartFile file,
                                                   @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        Long teacherId = ((UserPrincipal) userDetails).getId();
        excelImportService.importAttendance(file, teacherId);
        return ResponseEntity.ok("Attendance imported");
    }

    @PostMapping("/marks")
    public ResponseEntity<String> addMarks(@RequestBody MarkRequest request,
                                           @AuthenticationPrincipal UserDetails userDetails) {
        Long teacherId = ((UserPrincipal) userDetails).getId();
        markService.addMarks(request, teacherId);
        return ResponseEntity.ok("Marks added");
    }

    @PostMapping("/marks/import")
    public ResponseEntity<String> importMarks(@RequestParam("file") MultipartFile file,
                                              @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        Long teacherId = ((UserPrincipal) userDetails).getId();
        excelImportService.importMarks(file, teacherId);
        return ResponseEntity.ok("Marks imported");
    }

    @GetMapping("/attendance")
    public ResponseEntity<?> getMyAttendance(@AuthenticationPrincipal UserDetails userDetails) throws JsonProcessingException {
        Long teacherId = ((UserPrincipal) userDetails).getId();
        // Note: getTeacherAttendance currently expects YearMonth, adjust as needed
        return ResponseEntity.ok(attendanceService.getTeacherAttendance(teacherId, YearMonth.now()));
    }

    @GetMapping("/salary-slip")
    public ResponseEntity<?> getSalarySlip(@AuthenticationPrincipal UserDetails userDetails) {
        Long teacherId = ((UserPrincipal) userDetails).getId();
        return ResponseEntity.ok(salaryService.generateSalarySlip(teacherId, YearMonth.now()));
    }
}