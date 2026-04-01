package com.gradelabs.dto.response;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class StudentResponse {
    private Long id;
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String rollNumber;
    private String fatherName;
    private String motherName;
    private String parentContact;
    private String parentEmail;
    private Long classId;
    private BigDecimal feesPaid;
    private BigDecimal feesTotal;
}