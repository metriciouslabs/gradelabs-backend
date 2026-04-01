package com.gradelabs.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class MarkRequest {
    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Exam ID is required")
    private Long examId;

    private Long chapterId;   // optional for chapter-wise marks

    @NotNull(message = "Marks obtained is required")
    private BigDecimal marksObtained;

    @NotNull(message = "Max marks is required")
    private BigDecimal maxMarks;
}