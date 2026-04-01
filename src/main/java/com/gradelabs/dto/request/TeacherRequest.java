package com.gradelabs.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class TeacherRequest {
    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    private BigDecimal salary;
    private String specializationSubject;

    private List<String> previousSchools;   // list of school names where teacher worked earlier

    @NotNull(message = "Class ID assignment is required")
    private Long assignedClassId;
}