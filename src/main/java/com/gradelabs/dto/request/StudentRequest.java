package com.gradelabs.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class StudentRequest {

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "Roll number is required")
    private String rollNumber;

    private String fatherName;
    private String motherName;
    private String parentContact;
    private String parentEmail;

    @NotNull(message = "Class ID is required")
    private Long classId;

    private BigDecimal feesPaid = BigDecimal.ZERO;
    private BigDecimal feesTotal = BigDecimal.ZERO;
}