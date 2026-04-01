package com.gradelabs.dto.response;

import lombok.Data;

@Data
public class ClassResponse {
    private Long id;
    private String name;
    private String section;
    private Long schoolId;
}