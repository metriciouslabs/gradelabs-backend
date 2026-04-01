package com.gradelabs.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.gradelabs.dto.request.SchoolRequest;
import com.gradelabs.dto.response.SchoolResponse;
import com.gradelabs.entity.School;
import com.gradelabs.service.ExcelImportService;
import com.gradelabs.service.SchoolService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller for GradeLabsAdmin - manages schools across the platform.
 * All endpoints require ROLE_GRADELABS_ADMIN.
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('GRADELABS_ADMIN')")
public class AdminController {

    private final SchoolService schoolService;
    private final ExcelImportService excelImportService;

    public AdminController(SchoolService schoolService, ExcelImportService excelImportService) {
        this.schoolService = schoolService;
        this.excelImportService = excelImportService;
    }

    /**
     * Get all registered schools.
     * @return list of schools
     */
    @GetMapping("/schools")
    public ResponseEntity<List<SchoolResponse>> getAllSchools() {
        List<School> schools = schoolService.getAllSchools();
        List<SchoolResponse> responses = schools.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    /**
     * Get a specific school by ID.
     * @param id school ID
     * @return school details
     */
    @GetMapping("/schools/{id}")
    public ResponseEntity<SchoolResponse> getSchoolById(@PathVariable Long id) {
        School school = schoolService.getSchoolById(id);
        return ResponseEntity.ok(convertToResponse(school));
    }

    /**
     * Register a new school (manual entry).
     * @param request school registration data
     * @return created school
     */
    @PostMapping("/schools")
    public ResponseEntity<SchoolResponse> createSchool(@Valid @RequestBody SchoolRequest request) {
        School school = schoolService.createSchool(request);
        return new ResponseEntity<>(convertToResponse(school), HttpStatus.CREATED);
    }

    /**
     * Bulk import schools via Excel file.
     * @param file Excel file with school data
     * @return success message
     */
    @PostMapping("/schools/import")
    public ResponseEntity<String> importSchools(@RequestParam("file") MultipartFile file) {
        try {
            excelImportService.importSchools(file);
            return ResponseEntity.ok("Schools imported successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Import failed: " + e.getMessage());
        }
    }

    /**
     * Update an existing school.
     * @param id school ID
     * @param request updated school data
     * @return updated school
     */
    @PutMapping("/schools/{id}")
    public ResponseEntity<SchoolResponse> updateSchool(@PathVariable Long id,
                                                       @Valid @RequestBody SchoolRequest request) {
        School school = schoolService.updateSchool(id, request);
        return ResponseEntity.ok(convertToResponse(school));
    }

    /**
     * Delete a school (soft delete or permanent).
     * @param id school ID
     * @return no content
     */
    @DeleteMapping("/schools/{id}")
    public ResponseEntity<Void> deleteSchool(@PathVariable Long id) {
        schoolService.deleteSchool(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get platform statistics (total schools, students, teachers, etc.).
     * @return stats map
     */
    @GetMapping("/stats")
    public ResponseEntity<?> getPlatformStats() throws JsonProcessingException {
        return ResponseEntity.ok(schoolService.getPlatformStatistics());
    }

    private SchoolResponse convertToResponse(School school) {
        SchoolResponse response = new SchoolResponse();
        response.setId(school.getId());
        response.setName(school.getName());
        response.setEmail(school.getEmail());
        response.setPrincipalName(school.getPrincipalName());
        response.setAddress(school.getAddress());
        response.setRegistrationId(school.getRegistrationId());
        response.setCreatedAt(school.getCreatedAt());
        return response;
    }
}