package com.gradelabs.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class Student {
    private Long id;
    private Long userId;
    private String rollNumber;
    private String fatherName;
    private String motherName;
    private String parentContact;
    private String parentEmail;
    private Long classId;
    private BigDecimal feesPaid;  // track fees paid
    private BigDecimal feesTotal;
}