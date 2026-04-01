package com.gradelabs.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Event {
    private Long id;
    private String title;
    private String description;
    private String type;      // EXAM, CONTEST, EXHIBITION
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer maxParticipants;
    private Long postedBy;    // userId (teacher or school admin)
    private Long schoolId;
    private LocalDateTime createdAt;
}