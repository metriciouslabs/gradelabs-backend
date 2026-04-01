package com.gradelabs.service;

import com.gradelabs.dto.request.TeacherRequest;
import com.gradelabs.entity.Teacher;
import com.gradelabs.entity.TeacherPreviousSchool;
import com.gradelabs.entity.User;
import com.gradelabs.exception.ResourceNotFoundException;
import com.gradelabs.repository.TeacherPreviousSchoolRepository;
import com.gradelabs.repository.TeacherRepository;
import com.gradelabs.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final TeacherPreviousSchoolRepository previousSchoolRepository;
    private final PasswordEncoder passwordEncoder;

    public TeacherService(TeacherRepository teacherRepository,
                          UserRepository userRepository,
                          TeacherPreviousSchoolRepository previousSchoolRepository,
                          PasswordEncoder passwordEncoder) {
        this.teacherRepository = teacherRepository;
        this.userRepository = userRepository;
        this.previousSchoolRepository = previousSchoolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Teacher> getTeachersBySchool(Long schoolId) {
        return teacherRepository.findBySchoolId(schoolId);
    }

    public Teacher addTeacher(TeacherRequest request, Long schoolId) {
        // Create user
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setRole("TEACHER");
        userRepository.save(user);

        // Create teacher
        Teacher teacher = new Teacher();
        teacher.setUserId(user.getId());
        teacher.setSchoolId(schoolId);
        teacher.setSalary(request.getSalary());
        teacher.setSpecializationSubject(request.getSpecializationSubject());
        teacherRepository.save(teacher);

        // Save previous schools
        if (request.getPreviousSchools() != null) {
            for (String schoolName : request.getPreviousSchools()) {
                TeacherPreviousSchool prev = new TeacherPreviousSchool();
                prev.setTeacherId(teacher.getId());
                prev.setSchoolName(schoolName);
                previousSchoolRepository.save(prev);
            }
        }
        return teacher;
    }

    public Teacher updateTeacher(Long teacherId, TeacherRequest request) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher", "id", teacherId));
        User user = userRepository.findById(teacher.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", teacher.getUserId()));

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        userRepository.save(user);

        teacher.setSalary(request.getSalary());
        teacher.setSpecializationSubject(request.getSpecializationSubject());
        teacherRepository.save(teacher);

        // Update previous schools (optional: clear and re-add)
        return teacher;
    }

    public void deleteTeacher(Long teacherId) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher", "id", teacherId));
        userRepository.deleteById(teacher.getUserId());
        teacherRepository.deleteById(teacherId);
    }
}