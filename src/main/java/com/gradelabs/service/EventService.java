package com.gradelabs.service;

import com.gradelabs.dto.request.EventRequest;
import com.gradelabs.dto.response.EventResponse;
import com.gradelabs.entity.Event;
import com.gradelabs.entity.EventRegistration;
import com.gradelabs.exception.ResourceNotFoundException;
import com.gradelabs.repository.EventRegistrationRepository;
import com.gradelabs.repository.EventRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final EventRegistrationRepository registrationRepository;

    public EventService(EventRepository eventRepository,
                        EventRegistrationRepository registrationRepository) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
    }

    public Event createEvent(EventRequest request, Long postedBy, Long schoolId) {
        Event event = new Event();
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setType(request.getType());
        event.setStartDate(request.getStartDate());
        event.setEndDate(request.getEndDate());
        event.setMaxParticipants(request.getMaxParticipants());
        event.setPostedBy(postedBy);
        event.setSchoolId(schoolId);
        return eventRepository.save(event);
    }

    public List<EventResponse> getEventsBySchool(Long schoolId) {
        List<Event> events = eventRepository.findBySchoolId(schoolId);
        return events.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    public List<EventResponse> getUpcomingEvents() {
        List<Event> events = eventRepository.findUpcomingEvents();
        return events.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    public void registerStudent(Long eventId, Long studentId) {
        // Check if already registered
        if (registrationRepository.findByEventIdAndStudentId(eventId, studentId).isPresent()) {
            throw new RuntimeException("Student already registered for this event");
        }
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event", "id", eventId));
        // Check capacity
        long currentCount = registrationRepository.countByEventId(eventId);
        if (event.getMaxParticipants() != null && currentCount >= event.getMaxParticipants()) {
            throw new RuntimeException("Event registration is full");
        }
        EventRegistration registration = new EventRegistration();
        registration.setEventId(eventId);
        registration.setStudentId(studentId);
        registration.setStatus("PENDING");
        registrationRepository.save(registration);
    }

    public void approveRegistration(Long eventId, Long studentId) {
        EventRegistration registration = registrationRepository.findByEventIdAndStudentId(eventId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration", "eventId/studentId", eventId + "/" + studentId));
        registration.setStatus("APPROVED");
        registrationRepository.updateStatus(registration.getId(), "APPROVED");
    }

    public int getRegistrationCount(Long eventId) {
        return (int) registrationRepository.countByEventId(eventId);
    }

    private EventResponse convertToResponse(Event event) {
        EventResponse response = new EventResponse();
        response.setId(event.getId());
        response.setTitle(event.getTitle());
        response.setDescription(event.getDescription());
        response.setType(event.getType());
        response.setStartDate(event.getStartDate());
        response.setEndDate(event.getEndDate());
        response.setMaxParticipants(event.getMaxParticipants());
        response.setRegisteredCount(getRegistrationCount(event.getId()));
        // Determine status based on dates
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(event.getStartDate())) response.setStatus("UPCOMING");
        else if (now.isAfter(event.getEndDate())) response.setStatus("CLOSED");
        else response.setStatus("ONGOING");
        return response;
    }
}