package com.gradelabs.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EventRegistration {
    private Long id;
    private Long eventId;
    private Long studentId;
    private LocalDateTime registeredAt;
    private String status;    // PENDING, APPROVED, REJECTED
}