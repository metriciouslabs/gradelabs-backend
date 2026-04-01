package com.gradelabs.security;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.gradelabs.entity.User;
import com.gradelabs.repository.TeacherRepository;
import com.gradelabs.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Custom UserDetailsService that loads user details from the database.
 * Also fetches associated school ID for school administrators and teachers.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;

    public CustomUserDetailsService(UserRepository userRepository,
                                    TeacherRepository teacherRepository) {
        this.userRepository = userRepository;
        this.teacherRepository = teacherRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = null;
            user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
        AtomicReference<Long> schoolId = new AtomicReference<>();
        String role = user.getRole();

        // For SCHOOL_ADMIN, we need to fetch the associated school ID from the schools table
        // For TEACHER, fetch from teachers table
        if ("SCHOOL_ADMIN".equals(role)) {
            // Assuming the school admin's email matches the school's email or we have a mapping table.
            // For simplicity, we'll query the school by email (since school admin uses school email)
            // Alternatively, you can add a school_id column to users table.
            // Here we'll use a placeholder: you may need to adjust based on your schema.
            // Option: fetch from schools table where email = user's email
            // schoolRepository.findByEmail(email).ifPresent(s -> schoolId = s.getId());
        } else if ("TEACHER".equals(role)) {
            teacherRepository.findByUserId(user.getId())
                    .ifPresent(teacher -> schoolId.set(teacher.getSchoolId()));
        }

        return new UserPrincipal(user, schoolId.get());
    }
}