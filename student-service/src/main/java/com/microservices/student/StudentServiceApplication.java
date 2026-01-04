package com.microservices.student;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Student Service - A Microservice Example
 * 
 * This microservice manages student information.
 * It:
 * 1. Registers itself with Eureka (Service Discovery) - automatic in Spring Boot 3.x
 * 2. Provides REST API for student operations
 * 3. Publishes events to Kafka when students are created/updated
 * 4. Listens to Kafka events from other services
 */
@SpringBootApplication
public class StudentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentServiceApplication.class, args);
    }
}

