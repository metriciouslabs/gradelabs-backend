package com.gradelabs.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.gradelabs.dto.request.SchoolRequest;
import com.gradelabs.entity.School;
import com.gradelabs.entity.User;
import com.gradelabs.exception.ResourceNotFoundException;
import com.gradelabs.repository.SchoolRepository;
import com.gradelabs.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class SchoolService {

    private final SchoolRepository schoolRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public SchoolService(SchoolRepository schoolRepository,
                         UserRepository userRepository,
                         PasswordEncoder passwordEncoder) {
        this.schoolRepository = schoolRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<School> getAllSchools() {
        return schoolRepository.findAll();
    }

    public School getSchoolById(Long id) {
        return schoolRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("School", "id", id));
    }

    public School createSchool(SchoolRequest request) {
        // Check if school email already exists
        if (schoolRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("School with email " + request.getEmail() + " already exists");
        }

        // Create a User (principal) for authentication
        User principalUser = new User();
        principalUser.setEmail(request.getEmail());               // ✅ fixed: use request
        principalUser.setPassword(passwordEncoder.encode(request.getPassword()));
        principalUser.setFirstName(request.getPrincipalName());
        principalUser.setLastName("");
        principalUser.setRole("SCHOOL_ADMIN");
        userRepository.save(principalUser);

        // Now create the School entity
        School school = new School();
        school.setName(request.getName());
        school.setEmail(request.getEmail());
        school.setPassword(passwordEncoder.encode(request.getPassword())); // optional, if school has its own password
        school.setPrincipalName(request.getPrincipalName());
        school.setAddress(request.getAddress());
        school.setRegistrationId(request.getRegistrationId() != null ? request.getRegistrationId() : generateRegistrationId());
        school.setCreatedAt(LocalDateTime.now());
        school.setUpdatedAt(LocalDateTime.now());

        return schoolRepository.save(school);
    }

    public School updateSchool(Long id, SchoolRequest request) {
        School school = getSchoolById(id);
        school.setName(request.getName());
        school.setEmail(request.getEmail());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            school.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        school.setPrincipalName(request.getPrincipalName());
        school.setAddress(request.getAddress());
        school.setRegistrationId(request.getRegistrationId());
        school.setUpdatedAt(LocalDateTime.now());
        schoolRepository.update(school);
        return school;
    }

    public void deleteSchool(Long id) {
        School school = getSchoolById(id);
        schoolRepository.deleteById(id);
        // Optionally also delete associated users, classes, etc. (cascade handled by DB or manual)
    }

    public Map<String, Object> getPlatformStatistics() throws JsonProcessingException {
        long totalSchools = schoolRepository.count();
        long totalUsers = userRepository.count();
        // Add more stats as needed (students, teachers, etc.)
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSchools", totalSchools);
        stats.put("totalUsers", totalUsers);
        return stats;
    }

    private String generateRegistrationId() {
        return "GRL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}