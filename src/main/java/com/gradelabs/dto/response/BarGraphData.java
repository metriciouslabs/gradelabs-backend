package com.gradelabs.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class BarGraphData {
    private List<SubjectMark> subjects = new ArrayList<>();

    public void addSubject(String name, BigDecimal obtained, BigDecimal max) {
        subjects.add(new SubjectMark(name, obtained, max));
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SubjectMark {
        private String name;
        private BigDecimal obtained;
        private BigDecimal max;
    }
}