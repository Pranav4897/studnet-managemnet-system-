package com.example.calculator.model;

import java.time.LocalDateTime;

public class AcademicEvent {

    private String eventType;   // e.g. "STATUS_CHANGE", "TRANSFER", "ADMISSION"
    private String description;
    private LocalDateTime timestamp;
    private String performedBy;

    public AcademicEvent() {}

    public AcademicEvent(String eventType, String description, String performedBy) {
        this.eventType = eventType;
        this.description = description;
        this.timestamp = LocalDateTime.now();
        this.performedBy = performedBy;
    }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getPerformedBy() { return performedBy; }
    public void setPerformedBy(String performedBy) { this.performedBy = performedBy; }
}
