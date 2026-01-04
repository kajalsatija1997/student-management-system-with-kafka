package com.microservices.course.service;

import com.microservices.course.dto.CourseEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Kafka Event Producer for Course Events
 */
@Service
public class CourseEventProducer {

    private static final Logger logger = LoggerFactory.getLogger(CourseEventProducer.class);
    private static final String TOPIC = "course-events";

    @Autowired
    private KafkaTemplate<String, CourseEvent> kafkaTemplate;

    public void sendCourseEvent(CourseEvent event) {
        logger.info("Publishing course event to Kafka: {}", event);
        kafkaTemplate.send(TOPIC, event);
        logger.info("Course event published successfully!");
    }
}

