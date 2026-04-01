package com.gradelabs.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.gradelabs.dto.response.BarGraphData;
import com.gradelabs.dto.response.PieChartData;
import com.gradelabs.dto.response.PerformanceInsight;
import com.gradelabs.security.UserPrincipal;
import com.gradelabs.service.AnalyticsService;
import com.gradelabs.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;

@RestController
@RequestMapping("/api/student")
public class StudentController {
    private final AnalyticsService analyticsService;
    private final StudentService studentService;

    public StudentController(AnalyticsService analyticsService, StudentService studentService) {
        this.analyticsService = analyticsService;
        this.studentService = studentService;
    }

    @GetMapping("/marksheet")
    public ResponseEntity<?> getMarksheet(@AuthenticationPrincipal UserDetails userDetails) {
        Long studentId = ((UserPrincipal) userDetails).getId();
        return ResponseEntity.ok(studentService.getMarksheet(studentId));
    }

    @GetMapping("/attendance")
    public ResponseEntity<?> getAttendance(@AuthenticationPrincipal UserDetails userDetails) throws JsonProcessingException {
        Long studentId = ((UserPrincipal) userDetails).getId();
        YearMonth currentMonth = YearMonth.now();
        return ResponseEntity.ok(studentService.getAttendance(studentId, currentMonth));
    }

    @GetMapping("/fees")
    public ResponseEntity<?> getFeesStatus(@AuthenticationPrincipal UserDetails userDetails) throws JsonProcessingException {
        Long studentId = ((UserPrincipal) userDetails).getId();
        return ResponseEntity.ok(studentService.getFeesStatus(studentId));
    }

    @GetMapping("/marks/bar-graph")
    public ResponseEntity<BarGraphData> getBarGraph(@AuthenticationPrincipal UserDetails userDetails) {
        Long studentId = ((UserPrincipal) userDetails).getId();
        return ResponseEntity.ok(analyticsService.getBarGraphData(studentId));
    }

    @GetMapping("/marks/pie-chart")
    public ResponseEntity<PieChartData> getPieChart(@RequestParam Long subjectId,
                                                    @AuthenticationPrincipal UserDetails userDetails) throws JsonProcessingException {
        Long studentId = ((UserPrincipal) userDetails).getId();
        return ResponseEntity.ok(analyticsService.getPieChartData(studentId, subjectId));
    }

    @GetMapping("/insights")
    public ResponseEntity<PerformanceInsight> getWeakAreas(@AuthenticationPrincipal UserDetails userDetails) throws JsonProcessingException {
        Long studentId = ((UserPrincipal) userDetails).getId();
        return ResponseEntity.ok(analyticsService.getPerformanceInsights(studentId));
    }
}