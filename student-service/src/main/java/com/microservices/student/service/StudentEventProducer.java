package com.microservices.student.service;

import com.microservices.student.dto.StudentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Kafka Event Producer
 * 
 * This service is responsible for sending messages to Kafka.
 * When we publish an event, any service listening to the topic
 * will receive the message.
 */
@Service
public class StudentEventProducer {

    private static final Logger logger = LoggerFactory.getLogger(StudentEventProducer.class);
    private static final String TOPIC = "student-events";  // Kafka topic name

    @Autowired
    private KafkaTemplate<String, StudentEvent> kafkaTemplate;

    /**
     * Send a student event to Kafka
     * 
     * @param event The student event to send
     */
    public void sendStudentEvent(StudentEvent event) {
        logger.info("Publishing student event to Kafka: {}", event);
        kafkaTemplate.send(TOPIC, event);
        logger.info("Student event published successfully!");
    }
}

