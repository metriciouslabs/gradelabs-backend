package com.gradelabs.dto.response;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class TeacherResponse {
    private Long id;
    private Long userId;
    private Long schoolId;
    private BigDecimal salary;
    private String specializationSubject;
    // optional: include user details like firstName, lastName, email
}