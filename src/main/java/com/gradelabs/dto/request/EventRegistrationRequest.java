package com.gradelabs.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EventRegistrationRequest {
    @NotNull(message = "Event ID is required")
    private Long eventId;

    // Student ID is usually taken from authenticated user, but can be provided explicitly if needed
    private Long studentId;
}