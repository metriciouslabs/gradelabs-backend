package com.gradelabs.service;

import com.gradelabs.dto.request.ClassRequest;
import com.gradelabs.entity.ClassEntity;
import com.gradelabs.exception.ResourceNotFoundException;
import com.gradelabs.repository.ClassRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClassService {

    private final ClassRepository classRepository;

    public ClassService(ClassRepository classRepository) {
        this.classRepository = classRepository;
    }

    public List<ClassEntity> getClassesBySchool(Long schoolId) {
        return classRepository.findBySchoolId(schoolId);
    }

    public ClassEntity addClass(ClassRequest request, Long schoolId) {
        ClassEntity classEntity = new ClassEntity();
        classEntity.setSchoolId(schoolId);
        classEntity.setName(request.getName());
        classEntity.setSection(request.getSection());
        return classRepository.save(classEntity);
    }

    public ClassEntity updateClass(Long classId, ClassRequest request) {
        ClassEntity classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class", "id", classId));
        classEntity.setName(request.getName());
        classEntity.setSection(request.getSection());
        classRepository.save(classEntity);
        return classEntity;
    }

    public void deleteClass(Long classId) {
        classRepository.deleteById(classId);
    }
}