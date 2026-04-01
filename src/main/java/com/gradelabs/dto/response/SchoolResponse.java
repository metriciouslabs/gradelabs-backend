package com.gradelabs.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SchoolResponse {
    private Long id;
    private String name;
    private String email;
    private String principalName;
    private String address;
    private String registrationId;
    private LocalDateTime createdAt;
}