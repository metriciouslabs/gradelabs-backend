package com.gradelabs.entity;

import lombok.Data;

@Data
public class TeacherPreviousSchool {
    private Long id;
    private Long teacherId;
    private String schoolName;
}