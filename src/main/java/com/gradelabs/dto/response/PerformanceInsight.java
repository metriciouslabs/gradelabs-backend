package com.gradelabs.dto.response;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class PerformanceInsight {
    private Map<String, List<String>> weakAreas;   // subject -> list of weak chapters
    private String suggestions;
    private Double overallPercentage;
    private String performanceGrade;   // A, B, C, D, F
    private List<String> strengths;    // subjects where score > 75%
}