package com.gradelabs.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class School {
    private Long id;
    private String name;
    private String email;
    private String password;
    private String principalName;
    private String address;
    private String registrationId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}