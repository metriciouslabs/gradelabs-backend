package com.gradelabs.repository;

import com.gradelabs.entity.Event;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class EventRepository {

    private final D1Client d1Client;

    public EventRepository(D1Client d1Client) {
        this.d1Client = d1Client;
    }

    public Event save(Event event) {
        String sql = "INSERT INTO events (title, description, type, start_date, end_date, max_participants, posted_by, school_id, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        d1Client.executeQuery(sql,
                event.getTitle(),
                event.getDescription(),
                event.getType(),
                event.getStartDate(),
                event.getEndDate(),
                event.getMaxParticipants(),
                event.getPostedBy(),
                event.getSchoolId(),
                LocalDateTime.now());
        return event;
    }

    public Optional<Event> findById(Long id) {
        String sql = "SELECT * FROM events WHERE id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, id);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToEvent(rows.get(0)));
    }

    public List<Event> findBySchoolId(Long schoolId) {
        String sql = "SELECT * FROM events WHERE school_id = ? ORDER BY start_date DESC";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, schoolId);
        List<Event> events = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            events.add(mapToEvent(row));
        }
        return events;
    }

    public List<Event> findUpcomingEvents() {
        String sql = "SELECT * FROM events WHERE start_date > ? ORDER BY start_date ASC";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, LocalDateTime.now());
        List<Event> events = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            events.add(mapToEvent(row));
        }
        return events;
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM events WHERE id = ?";
        d1Client.executeQuery(sql, id);
    }

    private Event mapToEvent(Map<String, Object> row) {
        Event event = new Event();
        event.setId(((Number) row.get("id")).longValue());
        event.setTitle((String) row.get("title"));
        event.setDescription((String) row.get("description"));
        event.setType((String) row.get("type"));
        event.setStartDate(LocalDateTime.parse(row.get("start_date").toString()));
        event.setEndDate(LocalDateTime.parse(row.get("end_date").toString()));
        event.setMaxParticipants(row.get("max_participants") != null ? ((Number) row.get("max_participants")).intValue() : null);
        event.setPostedBy(((Number) row.get("posted_by")).longValue());
        event.setSchoolId(((Number) row.get("school_id")).longValue());
        event.setCreatedAt(LocalDateTime.parse(row.get("created_at").toString()));
        return event;
    }
}