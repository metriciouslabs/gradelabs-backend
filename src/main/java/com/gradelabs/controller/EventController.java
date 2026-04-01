package com.gradelabs.controller;

import com.gradelabs.dto.request.EventRequest;
import com.gradelabs.dto.response.EventResponse;
import com.gradelabs.entity.Event;
import com.gradelabs.security.UserPrincipal;
import com.gradelabs.service.EventService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    public ResponseEntity<Event> createEvent(@RequestBody EventRequest request,
                                             @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = ((UserPrincipal) userDetails).getId();
        Long schoolId = ((UserPrincipal) userDetails).getSchoolId();
        return ResponseEntity.ok(eventService.createEvent(request, userId, schoolId));
    }

    @GetMapping
    public ResponseEntity<List<EventResponse>> getUpcomingEvents() {
        return ResponseEntity.ok(eventService.getUpcomingEvents());
    }

    @PostMapping("/{eventId}/register")
    public ResponseEntity<String> registerForEvent(@PathVariable Long eventId,
                                                   @AuthenticationPrincipal UserDetails userDetails) {
        Long studentId = ((UserPrincipal) userDetails).getId();
        eventService.registerStudent(eventId, studentId);
        return ResponseEntity.ok("Registered successfully");
    }
}