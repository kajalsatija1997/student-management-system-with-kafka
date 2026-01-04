package com.microservices.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Eureka Service Discovery Server
 * 
 * This is the service discovery server that acts as a registry for all microservices.
 * When microservices start, they register themselves with Eureka.
 * Other services can then discover and communicate with registered services.
 * 
 * Think of it like a phone book - services register their "phone number" (URL) here,
 * and other services can look them up when they need to talk to them.
 */
@SpringBootApplication
@EnableEurekaServer  // This annotation enables Eureka Server functionality
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}

