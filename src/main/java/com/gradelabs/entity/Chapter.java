package com.gradelabs.entity;

import lombok.Data;

@Data
public class Chapter {
    private Long id;
    private Long subjectId;
    private String name;
    private Integer orderIndex;
}