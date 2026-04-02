package com.gradelabs.controller;

import com.gradelabs.dto.request.LoginRequest;
import com.gradelabs.dto.response.JwtResponse;
import com.gradelabs.entity.User;
import com.gradelabs.repository.UserRepository;
import com.gradelabs.service.AuthService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UserRepository userRepository;
    public AuthController(AuthService authService, UserRepository userRepository) { this.authService = authService;
        this.userRepository = userRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("Received login request: {}", loginRequest.getPassword());
        String token = authService.authenticate(loginRequest.getEmail(), loginRequest.getPassword());
        return ResponseEntity.ok(new JwtResponse(token));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestParam String email) {
        authService.sendPasswordResetEmail(email);
        return ResponseEntity.ok("Password reset email sent");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestParam String token, @RequestParam String newPassword) {
        authService.resetPassword(token, newPassword);
        return ResponseEntity.ok("Password reset successfully");
    }
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User request) {
        // Check if email already exists
        log.info("Received request to register user: {}", request);
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email already registered");
        }
        // Encode password
        request.setPassword(authService.encodePassword(request.getPassword()));
        // Set timestamps
        request.setCreatedAt(LocalDateTime.now());
        request.setUpdatedAt(LocalDateTime.now());
        // Force role to STUDENT (ignore any role sent from client)
        request.setRole(request.getRole());
        userRepository.save(request);
        // Auto-login and return JWT
        String token = authService.authenticate(request.getEmail(), request.getPassword());
        return ResponseEntity.ok(new JwtResponse(token));
    }
}