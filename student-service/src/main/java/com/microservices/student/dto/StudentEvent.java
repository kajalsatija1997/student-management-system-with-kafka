package com.microservices.student.dto;

/**
 * Student Event - Message sent to Kafka
 * 
 * When a student is created or updated, we send an event to Kafka.
 * Other services (like Course Service) can listen to these events
 * and react accordingly.
 */
public class StudentEvent {
    private String eventType;  // "STUDENT_CREATED", "STUDENT_UPDATED", etc.
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private String message;

    public StudentEvent() {
    }

    public StudentEvent(String eventType, Long studentId, String studentName, String studentEmail, String message) {
        this.eventType = eventType;
        this.studentId = studentId;
        this.studentName = studentName;
        this.studentEmail = studentEmail;
        this.message = message;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentEmail() {
        return studentEmail;
    }

    public void setStudentEmail(String studentEmail) {
        this.studentEmail = studentEmail;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

