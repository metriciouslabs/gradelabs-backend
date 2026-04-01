package com.gradelabs.entity;

import lombok.Data;
import java.time.LocalDate;

@Data
public class Exam {
    private Long id;
    private String name;
    private Long classId;
    private Long subjectId;
    private LocalDate date;
}