package com.gradelabs.entity;

import lombok.Data;
import java.time.LocalDate;

@Data
public class Attendance {
    private Long id;
    private Long studentId;   // nullable
    private Long teacherId;   // nullable
    private LocalDate date;
    private String status;    // PRESENT, ABSENT, HOLIDAY, LEAVE
}