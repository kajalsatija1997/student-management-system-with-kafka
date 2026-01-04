package com.microservices.course;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Course Service - Another Microservice Example
 * 
 * This microservice manages course information.
 * It demonstrates:
 * 1. Service Discovery (registers with Eureka) - automatic in Spring Boot 3.x
 * 2. Kafka Producer (publishes course events)
 * 3. Kafka Consumer (listens to student events)
 */
@SpringBootApplication
public class CourseServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CourseServiceApplication.class, args);
    }
}

