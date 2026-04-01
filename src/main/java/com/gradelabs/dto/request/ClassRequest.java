package com.gradelabs.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ClassRequest {
    @NotBlank(message = "Class name is required (e.g., 1, 2, 3)")
    private String name;

    @NotBlank(message = "Section is required (e.g., A, B, C)")
    private String section;
}