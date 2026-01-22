package com.example.ems.messaging;

import java.time.Instant;

public class EmployeeEvent {
    private EmployeeEventType eventType;
    private Long employeeId;
    private String employeeEmail;
    private Instant timestamp;

    public EmployeeEvent() {}

    public EmployeeEvent(EmployeeEventType eventType, Long employeeId, String employeeEmail, Instant timestamp) {
        this.eventType = eventType;
        this.employeeId = employeeId;
        this.employeeEmail = employeeEmail;
        this.timestamp = timestamp;
    }

    public EmployeeEventType getEventType() { return eventType; }
    public void setEventType(EmployeeEventType eventType) { this.eventType = eventType; }

    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }

    public String getEmployeeEmail() { return employeeEmail; }
    public void setEmployeeEmail(String employeeEmail) { this.employeeEmail = employeeEmail; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}
