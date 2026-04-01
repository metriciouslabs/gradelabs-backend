package com.gradelabs.repository;

import com.gradelabs.entity.TeacherPreviousSchool;
import org.springframework.stereotype.Repository;
import java.util.Map;

@Repository
public class TeacherPreviousSchoolRepository {

    private final D1Client d1Client;

    public TeacherPreviousSchoolRepository(D1Client d1Client) {
        this.d1Client = d1Client;
    }

    public void save(TeacherPreviousSchool prev) {
        String sql = "INSERT INTO teacher_previous_schools (teacher_id, school_name) VALUES (?, ?)";
        d1Client.executeQuery(sql, prev.getTeacherId(), prev.getSchoolName());
    }
}