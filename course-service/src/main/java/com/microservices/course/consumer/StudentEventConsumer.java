package com.microservices.course.consumer;

import com.microservices.course.dto.StudentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Kafka Event Consumer - Listens to Student Events
 */
@Service
public class StudentEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(StudentEventConsumer.class);

    @KafkaListener(topics = "student-events", groupId = "course-service-group")
    public void consumeStudentEvent(StudentEvent event) {
        logger.info("Course Service received student event: {}", event);
        
        // Business logic: React to student events
        // For example: Auto-enroll new students in default courses
        logger.info("Processing student event: {} for student: {}", 
                   event.getEventType(), event.getStudentName());
    }
}

