package com.microservices.course.dto;

/**
 * Course Event - Message sent to Kafka
 */
public class CourseEvent {
    private String eventType;
    private Long courseId;
    private String courseName;
    private String message;

    public CourseEvent() {
    }

    public CourseEvent(String eventType, Long courseId, String courseName, String message) {
        this.eventType = eventType;
        this.courseId = courseId;
        this.courseName = courseName;
        this.message = message;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

