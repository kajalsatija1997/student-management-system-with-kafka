package com.microservices.student.consumer;

import com.microservices.student.dto.CourseEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Kafka Event Consumer
 * 
 * This service listens to Kafka topics and receives messages
 * from other microservices (like Course Service).
 * 
 * When Course Service publishes an event, this method will be called.
 */
@Service
public class CourseEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(CourseEventConsumer.class);

    /**
     * Listen to course events from Kafka
     * 
     * @KafkaListener annotation tells Spring to automatically
     * listen to the "course-events" topic. When a message arrives,
     * this method is called.
     */
    @KafkaListener(topics = "course-events", groupId = "student-service-group")
    public void consumeCourseEvent(CourseEvent event) {
        logger.info("Student Service received course event: {}", event);
        
        // Here you can add business logic to react to course events
        // For example: notify students when a new course is created
        logger.info("Processing course event: {} for course: {}", 
                   event.getEventType(), event.getCourseName());
    }
}

