package com.gradelabs.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class PieChartData {
    private List<ChapterMark> chapters = new ArrayList<>();

    public void addChapter(String name, BigDecimal obtained, BigDecimal max) {
        chapters.add(new ChapterMark(name, obtained, max));
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ChapterMark {
        private String name;
        private BigDecimal obtained;
        private BigDecimal max;
    }
}