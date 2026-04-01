package com.gradelabs.repository;

import com.gradelabs.entity.EventRegistration;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class EventRegistrationRepository {

    private final D1Client d1Client;

    public EventRegistrationRepository(D1Client d1Client) {
        this.d1Client = d1Client;
    }

    public EventRegistration save(EventRegistration registration) {
        String sql = "INSERT INTO event_registrations (event_id, student_id, registered_at, status) VALUES (?, ?, ?, ?)";
        d1Client.executeQuery(sql,
                registration.getEventId(),
                registration.getStudentId(),
                LocalDateTime.now(),
                registration.getStatus());
        return registration;
    }

    public Optional<EventRegistration> findById(Long id) {
        String sql = "SELECT * FROM event_registrations WHERE id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, id);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToRegistration(rows.get(0)));
    }

    public List<EventRegistration> findByEventId(Long eventId) {
        String sql = "SELECT * FROM event_registrations WHERE event_id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, eventId);
        List<EventRegistration> registrations = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            registrations.add(mapToRegistration(row));
        }
        return registrations;
    }

    public Optional<EventRegistration> findByEventIdAndStudentId(Long eventId, Long studentId) {
        String sql = "SELECT * FROM event_registrations WHERE event_id = ? AND student_id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, eventId, studentId);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToRegistration(rows.get(0)));
    }

    public void updateStatus(Long id, String status) {
        String sql = "UPDATE event_registrations SET status = ? WHERE id = ?";
        d1Client.executeQuery(sql, status, id);
    }

    public long countByEventId(Long eventId) {
        String sql = "SELECT COUNT(*) as count FROM event_registrations WHERE event_id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, eventId);
        if (rows.isEmpty()) return 0;
        return (long) rows.get(0).get("count");
    }

    private EventRegistration mapToRegistration(Map<String, Object> row) {
        EventRegistration registration = new EventRegistration();
        registration.setId(((Number) row.get("id")).longValue());
        registration.setEventId(((Number) row.get("event_id")).longValue());
        registration.setStudentId(((Number) row.get("student_id")).longValue());
        registration.setRegisteredAt(LocalDateTime.parse(row.get("registered_at").toString()));
        registration.setStatus((String) row.get("status"));
        return registration;
    }
}