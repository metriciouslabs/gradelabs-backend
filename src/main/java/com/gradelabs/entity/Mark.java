package com.gradelabs.entity;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class Mark {
    private Long id;
    private Long studentId;
    private Long examId;
    private Long chapterId;   // optional, for chapter-wise marks
    private BigDecimal marksObtained;
    private BigDecimal maxMarks;
}