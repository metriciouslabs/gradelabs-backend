package com.gradelabs.entity;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class Teacher {
    private Long id;
    private Long userId;
    private Long schoolId;
    private BigDecimal salary;
    private String specializationSubject;
}