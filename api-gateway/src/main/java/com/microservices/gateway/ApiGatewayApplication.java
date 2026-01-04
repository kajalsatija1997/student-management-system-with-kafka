package com.microservices.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * API Gateway
 * 
 * The API Gateway is the single entry point for all client requests.
 * Instead of clients calling each microservice directly, they call
 * the gateway, which routes requests to the appropriate service.
 * 
 * Benefits:
 * - Single entry point
 * - Load balancing
 * - Authentication/Authorization
 * - Request routing
 * 
 * Note: Eureka client is automatically enabled in Spring Boot 3.x
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}

