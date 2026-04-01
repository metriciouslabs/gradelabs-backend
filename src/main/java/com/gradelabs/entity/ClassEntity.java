package com.gradelabs.entity;

import lombok.Data;

@Data
public class ClassEntity {
    private Long id;
    private Long schoolId;
    private String name;      // e.g., "1", "2", "3"
    private String section;   // A, B, C, D, E
}