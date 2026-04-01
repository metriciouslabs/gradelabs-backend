package com.gradelabs.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.gradelabs.dto.response.BarGraphData;
import com.gradelabs.dto.response.PerformanceInsight;
import com.gradelabs.dto.response.PieChartData;
import com.gradelabs.entity.Chapter;
import com.gradelabs.entity.Exam;
import com.gradelabs.entity.Mark;
import com.gradelabs.entity.Subject;
import com.gradelabs.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final MarkRepository markRepository;
    private final SubjectRepository subjectRepository;
    private final ChapterRepository chapterRepository;
    private final ExamRepository examRepository;
    private final StudentRepository studentRepository;

    public AnalyticsService(MarkRepository markRepository,
                            SubjectRepository subjectRepository,
                            ChapterRepository chapterRepository,
                            ExamRepository examRepository,
                            StudentRepository studentRepository) {
        this.markRepository = markRepository;
        this.subjectRepository = subjectRepository;
        this.chapterRepository = chapterRepository;
        this.examRepository = examRepository;
        this.studentRepository = studentRepository;
    }

    /**
     * Get bar graph data: subject-wise marks for a student (latest exam per subject).
     */
    public BarGraphData getBarGraphData(Long studentId) {
        List<Mark> latestMarks = markRepository.findLatestMarksByStudent(studentId);
        Map<Long, Subject> subjectCache = new HashMap<>();
        Map<Long, Exam> examCache = new HashMap<>();

        BarGraphData data = new BarGraphData();

        for (Mark mark : latestMarks) {
            Exam exam = examCache.computeIfAbsent(mark.getExamId(),
                    id -> {
                 return examRepository.findById(id).orElse(null);
                    });
            if (exam == null) continue;

            Subject subject = subjectCache.computeIfAbsent(exam.getSubjectId(),
                    id -> {

                            return subjectRepository.findById(id).orElse(null);
                    });
            if (subject == null) continue;

            data.addSubject(subject.getName(), mark.getMarksObtained(), mark.getMaxMarks());
        }
        return data;
    }

    /**
     * Get pie chart data: chapter-wise marks for a specific subject and student.
     */
    public PieChartData getPieChartData(Long studentId, Long subjectId) throws JsonProcessingException {
        // Find all exams for this subject
        List<Exam> exams = examRepository.findBySubjectId(subjectId);
        if (exams.isEmpty()) return new PieChartData();

        // Collect all marks for those exams
        List<Mark> allMarks = new ArrayList<>();
        for (Exam exam : exams) {
            List<Mark> marks = markRepository.findByStudentAndExam(studentId, exam.getId());
            allMarks.addAll(marks);
        }

        PieChartData data = new PieChartData();
        for (Mark mark : allMarks) {
            if (mark.getChapterId() != null) {
                Chapter chapter = chapterRepository.findById(mark.getChapterId()).orElse(null);
                if (chapter != null) {
                    data.addChapter(chapter.getName(), mark.getMarksObtained(), mark.getMaxMarks());
                }
            } else {
                // If no chapter specified, treat as overall subject mark
                data.addChapter("Overall", mark.getMarksObtained(), mark.getMaxMarks());
            }
        }
        return data;
    }

    /**
     * Generate performance insights: weak areas, suggestions, overall percentage, grade.
     */
    public PerformanceInsight getPerformanceInsights(Long studentId) throws JsonProcessingException {
        PerformanceInsight insight = new PerformanceInsight();
        List<Mark> allMarks = markRepository.findByStudentId(studentId);

        if (allMarks.isEmpty()) {
            insight.setOverallPercentage(0.0);
            insight.setPerformanceGrade("N/A");
            insight.setWeakAreas(Collections.emptyMap());
            insight.setSuggestions("No marks data available.");
            insight.setStrengths(Collections.emptyList());
            return insight;
        }

        // Calculate overall percentage
        BigDecimal totalObtained = BigDecimal.ZERO;
        BigDecimal totalMax = BigDecimal.ZERO;
        for (Mark mark : allMarks) {
            totalObtained = totalObtained.add(mark.getMarksObtained());
            totalMax = totalMax.add(mark.getMaxMarks());
        }
        double overallPercent = totalMax.compareTo(BigDecimal.ZERO) == 0 ? 0 :
                totalObtained.divide(totalMax, 4, RoundingMode.HALF_UP).doubleValue() * 100;
        insight.setOverallPercentage(overallPercent);
        insight.setPerformanceGrade(calculateGrade(overallPercent));

        // Identify weak areas (marks < 60%)
        List<Mark> lowMarks = allMarks.stream()
                .filter(m -> m.getMarksObtained().divide(m.getMaxMarks(), 2, RoundingMode.HALF_UP)
                        .compareTo(BigDecimal.valueOf(0.6)) < 0)
                .collect(Collectors.toList());

        Map<String, List<String>> weakAreas = new HashMap<>();
        List<String> strengths = new ArrayList<>();

        for (Mark mark : lowMarks) {
            Exam exam = examRepository.findById(mark.getExamId()).orElse(null);
            if (exam == null) continue;
            Subject subject = subjectRepository.findById(exam.getSubjectId()).orElse(null);
            if (subject == null) continue;

            String chapterName = "General";
            if (mark.getChapterId() != null) {
                Chapter chapter = chapterRepository.findById(mark.getChapterId()).orElse(null);
                if (chapter != null) chapterName = chapter.getName();
            }
            weakAreas.computeIfAbsent(subject.getName(), k -> new ArrayList<>()).add(chapterName);
        }

        // Identify strengths (marks > 75%)
        for (Mark mark : allMarks) {
            if (mark.getMarksObtained().divide(mark.getMaxMarks(), 2, RoundingMode.HALF_UP)
                    .compareTo(BigDecimal.valueOf(0.75)) > 0) {
                Exam exam = examRepository.findById(mark.getExamId()).orElse(null);
                if (exam != null) {
                    Subject subject = subjectRepository.findById(exam.getSubjectId()).orElse(null);
                    if (subject != null && !strengths.contains(subject.getName())) {
                        strengths.add(subject.getName());
                    }
                }
            }
        }

        insight.setWeakAreas(weakAreas);
        insight.setStrengths(strengths);
        insight.setSuggestions(generateSuggestions(weakAreas));
        return insight;
    }

    private String calculateGrade(double percentage) {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 50) return "D";
        return "F";
    }

    private String generateSuggestions(Map<String, List<String>> weakAreas) {
        if (weakAreas.isEmpty()) {
            return "Excellent performance! Keep up the good work.";
        }
        StringBuilder sb = new StringBuilder("Focus on improving in: ");
        weakAreas.forEach((subject, chapters) -> {
            sb.append(subject).append(" (");
            sb.append(String.join(", ", chapters));
            sb.append("); ");
        });
        sb.append("Consider extra practice and revisiting these topics.");
        return sb.toString();
    }
}