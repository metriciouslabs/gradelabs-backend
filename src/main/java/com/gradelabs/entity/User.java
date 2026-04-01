package com.gradelabs.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class User {
    private Long id;
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private String role; // GRADELABS_ADMIN, SCHOOL_ADMIN, TEACHER, STUDENT
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}