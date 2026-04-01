package com.gradelabs.service;

import com.gradelabs.dto.request.MarkRequest;
import com.gradelabs.entity.Mark;
import com.gradelabs.repository.MarkRepository;
import org.springframework.stereotype.Service;

@Service
public class MarkService {

    private final MarkRepository markRepository;

    public MarkService(MarkRepository markRepository) {
        this.markRepository = markRepository;
    }

    public void addMarks(MarkRequest request, Long teacherId) {
        Mark mark = new Mark();
        mark.setStudentId(request.getStudentId());
        mark.setExamId(request.getExamId());
        mark.setChapterId(request.getChapterId());
        mark.setMarksObtained(request.getMarksObtained());
        mark.setMaxMarks(request.getMaxMarks());
        markRepository.save(mark);
    }

    public void addMarks(Mark mark, Long teacherId) {
        markRepository.save(mark);
    }
}