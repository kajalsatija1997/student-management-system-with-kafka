# Complete Beginner's Guide to Microservices Project

## Table of Contents
1. [What is a Microservice?](#what-is-a-microservice)
2. [What We're Building](#what-were-building)
3. [Understanding Each Component](#understanding-each-component)
4. [How They Work Together](#how-they-work-together)
5. [Step-by-Step: Creating This Project](#step-by-step-creating-this-project)
6. [Understanding the Code](#understanding-the-code)
7. [Testing and Running](#testing-and-running)

---

## What is a Microservice?

### Traditional Monolithic Application
Imagine a big restaurant where:
- One chef does everything (cooking, serving, cleaning, billing)
- If the chef gets sick, the whole restaurant closes
- To serve more customers, you need to hire more complete chefs

**Problems:**
- Hard to scale (can't just add more waiters)
- If one part breaks, everything breaks
- Hard for multiple teams to work together

### Microservices Architecture
Now imagine a restaurant with specialized workers:
- **Chef** (Student Service) - Only cooks
- **Waiter** (Course Service) - Only serves
- **Cashier** (API Gateway) - Handles payments
- **Manager** (Eureka) - Knows where everyone is

**Benefits:**
- Each worker can be scaled independently
- If the chef is busy, you can add more chefs
- If one worker is sick, others keep working
- Different teams can work on different workers

### Real-World Example
Think of Netflix:
- **User Service** - Manages user accounts
- **Video Service** - Handles video streaming
- **Recommendation Service** - Suggests movies
- **Payment Service** - Handles subscriptions

Each service runs independently but works together!

---

## What We're Building

We're building a **Student Management System** with 4 microservices:

```
┌─────────────────────────────────────────────────────────┐
│                    STUDENT MANAGEMENT                   │
│                    SYSTEM (Microservices)               │
└─────────────────────────────────────────────────────────┘
                            │
                            ▼
        ┌───────────────────────────────────┐
        │      API GATEWAY (Port 8080)      │
        │   Single Entry Point for Clients │
        └───────────────┬───────────────────┘
                        │
        ┌───────────────┴───────────────┐
        │                               │
        ▼                               ▼
┌───────────────┐              ┌───────────────┐
│   STUDENT     │              │    COURSE     │
│   SERVICE     │              │    SERVICE     │
│  (Port 8081)  │              │  (Port 8082)  │
└───────┬───────┘              └───────┬───────┘
        │                               │
        └───────────────┬───────────────┘
                        │
        ┌───────────────┴───────────────┐
        │                               │
        ▼                               ▼
┌───────────────┐              ┌───────────────┐
│    KAFKA      │              │    EUREKA     │
│  (Port 9092)  │              │  (Port 8761)  │
│  Message Bus  │              │Service Registry│
└───────────────┘              └───────────────┘
```

---

## Understanding Each Component

### 1. **Eureka Server (Service Discovery)**
**Port:** 8761  
**What it does:** Acts like a phone book for services

**Real-world analogy:**
- Like a receptionist who knows where everyone is
- When a service starts, it tells Eureka: "Hey, I'm Student Service, I'm at port 8081"
- Other services ask Eureka: "Where is Student Service?" and Eureka tells them

**Why we need it:**
- Services don't need to hardcode URLs
- If a service moves to a different port, others still find it
- Enables load balancing (multiple instances of same service)

**Key Code:**
```java
@EnableEurekaServer  // Makes this a service registry
```

---

### 2. **Student Service**
**Port:** 8081  
**What it does:** Manages student information

**Responsibilities:**
- Create, read, update, delete students
- Publishes events to Kafka when students are created/updated
- Listens to course events from Kafka

**Endpoints:**
- `GET /api/students` - Get all students
- `GET /api/students/{id}` - Get student by ID
- `POST /api/students` - Create a student
- `PUT /api/students/{id}` - Update a student
- `DELETE /api/students/{id}` - Delete a student

**Key Components:**
- **Controller** - Handles HTTP requests
- **Service** - Business logic
- **Model** - Student data structure
- **Producer** - Sends events to Kafka
- **Consumer** - Receives events from Kafka

---

### 3. **Course Service**
**Port:** 8082  
**What it does:** Manages course information

**Responsibilities:**
- Create, read, update, delete courses
- Publishes events to Kafka when courses are created/updated
- Listens to student events from Kafka

**Endpoints:**
- `GET /api/courses` - Get all courses
- `GET /api/courses/{id}` - Get course by ID
- `POST /api/courses` - Create a course
- `PUT /api/courses/{id}` - Update a course
- `DELETE /api/courses/{id}` - Delete a course

---

### 4. **API Gateway**
**Port:** 8080  
**What it does:** Single entry point for all requests

**Why we need it:**
- Clients don't need to know individual service URLs
- Can add authentication/authorization in one place
- Load balancing across service instances
- Request routing

**How it works:**
```
Client Request: http://localhost:8080/api/students
                    │
                    ▼
            API Gateway receives request
                    │
                    ▼
        Checks routing rules: /api/students → student-service
                    │
                    ▼
        Asks Eureka: "Where is student-service?"
                    │
                    ▼
        Eureka: "It's at localhost:8081"
                    │
                    ▼
        Gateway forwards request to Student Service
                    │
                    ▼
        Student Service processes and returns response
                    │
                    ▼
        Gateway returns response to client
```

---

### 5. **Kafka (Message Broker)**
**Port:** 9092  
**What it does:** Enables asynchronous communication

**Real-world analogy:**
- Like a post office
- Services send "letters" (events) to Kafka
- Other services subscribe to receive those letters
- Services don't need to know about each other directly

**Why we use it:**
- **Loose Coupling:** Services don't directly call each other
- **Scalability:** Can handle millions of messages
- **Reliability:** Messages are stored, won't be lost
- **Event-Driven:** Services react to events

**How it works:**
```
Student Service creates a student
        │
        ▼
Publishes event to Kafka topic "student-events"
        │
        ▼
Kafka stores the event
        │
        ▼
Course Service (subscribed to "student-events") receives it
        │
        ▼
Course Service can react (e.g., auto-enroll in default courses)
```

**Topics (like mailboxes):**
- `student-events` - Events from Student Service
- `course-events` - Events from Course Service

---

## How They Work Together

### Scenario: Creating a Student

1. **Client sends request:**
   ```
   POST http://localhost:8080/api/students
   Body: {"name": "Alice", "email": "alice@example.com", "department": "CS"}
   ```

2. **API Gateway receives request:**
   - Sees path `/api/students`
   - Routes to `student-service`

3. **API Gateway asks Eureka:**
   - "Where is student-service?"
   - Eureka: "localhost:8081"

4. **API Gateway forwards to Student Service:**
   - Student Service receives request
   - Creates student in memory
   - Returns created student

5. **Student Service publishes event to Kafka:**
   - Sends event: "STUDENT_CREATED - Alice"
   - Kafka stores it in "student-events" topic

6. **Course Service receives event:**
   - Listens to "student-events" topic
   - Receives "STUDENT_CREATED" event
   - Can react (e.g., log it, auto-enroll, etc.)

7. **Response flows back:**
   - Student Service → API Gateway → Client

---

##  Step-by-Step: Creating This Project

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- Docker (for Kafka) - Optional for basic testing
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

---

### Step 1: Create Parent Project Structure

1. **Create a new folder:**
   ```bash
   mkdir Microservices
   cd Microservices
   ```

2. **Create parent `pom.xml`:**
   ```xml
   <?xml version="1.0" encoding="UTF-8"?>
   <project xmlns="http://maven.apache.org/POM/4.0.0"
            xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
            xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
            http://maven.apache.org/xsd/maven-4.0.0.xsd">
       <modelVersion>4.0.0</modelVersion>

       <groupId>com.microservices</groupId>
       <artifactId>microservices-parent</artifactId>
       <version>1.0.0</version>
       <packaging>pom</packaging>

       <name>Microservices Parent Project</name>

       <!-- List all child modules -->
       <modules>
           <module>eureka-server</module>
           <module>api-gateway</module>
           <module>student-service</module>
           <module>course-service</module>
       </modules>

       <!-- Spring Boot Parent - provides dependency management -->
       <parent>
           <groupId>org.springframework.boot</groupId>
           <artifactId>spring-boot-starter-parent</artifactId>
           <version>3.2.0</version>
           <relativePath/>
       </parent>

       <properties>
           <java.version>17</java.version>
           <spring-cloud.version>2023.0.0</spring-cloud.version>
       </properties>

       <!-- Spring Cloud Dependencies -->
       <dependencyManagement>
           <dependencies>
               <dependency>
                   <groupId>org.springframework.cloud</groupId>
                   <artifactId>spring-cloud-dependencies</artifactId>
                   <version>${spring-cloud.version}</version>
                   <type>pom</type>
                   <scope>import</scope>
               </dependency>
           </dependencies>
       </dependencyManagement>
   </project>
   ```

**Explanation:**
- `<packaging>pom</packaging>` - This is a parent project, not a JAR
- `<modules>` - Lists all child projects
- `<parent>` - Inherits Spring Boot configuration
- `<dependencyManagement>` - Manages versions for all children

---

### Step 2: Create Eureka Server

1. **Create folder structure:**
   ```bash
   mkdir -p eureka-server/src/main/java/com/microservices/eureka
   mkdir -p eureka-server/src/main/resources
   ```

2. **Create `eureka-server/pom.xml`:**
   ```xml
   <?xml version="1.0" encoding="UTF-8"?>
   <project xmlns="http://maven.apache.org/POM/4.0.0"
            xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
            xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
            http://maven.apache.org/xsd/maven-4.0.0.xsd">
       <modelVersion>4.0.0</modelVersion>

       <parent>
           <groupId>com.microservices</groupId>
           <artifactId>microservices-parent</artifactId>
           <version>1.0.0</version>
       </parent>

       <artifactId>eureka-server</artifactId>
       <name>Eureka Service Discovery Server</name>

       <dependencies>
           <!-- Eureka Server Dependency -->
           <dependency>
               <groupId>org.springframework.cloud</groupId>
               <artifactId>spring-cloud-starter-netflix-eureka-server</artifactId>
           </dependency>
       </dependencies>

       <build>
           <plugins>
               <plugin>
                   <groupId>org.springframework.boot</groupId>
                   <artifactId>spring-boot-maven-plugin</artifactId>
               </plugin>
           </plugins>
       </build>
   </project>
   ```

3. **Create `EurekaServerApplication.java`:**
   ```java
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
    */
   @SpringBootApplication
   @EnableEurekaServer  // This annotation enables Eureka Server functionality
   public class EurekaServerApplication {
       public static void main(String[] args) {
           SpringApplication.run(EurekaServerApplication.class, args);
       }
   }
   ```

4. **Create `application.yml`:**
   ```yaml
   server:
     port: 8761  # Eureka Server runs on port 8761

   spring:
     application:
       name: eureka-server

   eureka:
     instance:
       hostname: localhost
     client:
       # Eureka server doesn't need to register itself with another Eureka server
       register-with-eureka: false
       fetch-registry: false
       service-url:
         defaultZone: http://${eureka.instance.hostname}:${server.port}/eureka/
   ```

**Explanation:**
- `@EnableEurekaServer` - Makes this a service registry
- `register-with-eureka: false` - Server doesn't register itself
- `fetch-registry: false` - Server doesn't fetch from another server

---

### Step 3: Create Student Service

1. **Create folder structure:**
   ```bash
   mkdir -p student-service/src/main/java/com/microservices/student/{model,controller,service,consumer,dto}
   mkdir -p student-service/src/main/resources
   ```

2. **Create `student-service/pom.xml`:**
   ```xml
   <?xml version="1.0" encoding="UTF-8"?>
   <project xmlns="http://maven.apache.org/POM/4.0.0"
            xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
            xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
            http://maven.apache.org/xsd/maven-4.0.0.xsd">
       <modelVersion>4.0.0</modelVersion>

       <parent>
           <groupId>com.microservices</groupId>
           <artifactId>microservices-parent</artifactId>
           <version>1.0.0</version>
       </parent>

       <artifactId>student-service</artifactId>
       <name>Student Service</name>

       <dependencies>
           <!-- Spring Boot Web for REST API -->
           <dependency>
               <groupId>org.springframework.boot</groupId>
               <artifactId>spring-boot-starter-web</artifactId>
           </dependency>

           <!-- Eureka Client for Service Discovery -->
           <dependency>
               <groupId>org.springframework.cloud</groupId>
               <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
           </dependency>

           <!-- Kafka for messaging -->
           <dependency>
               <groupId>org.springframework.kafka</groupId>
               <artifactId>spring-kafka</artifactId>
           </dependency>

           <!-- Spring Boot Actuator for health checks -->
           <dependency>
               <groupId>org.springframework.boot</groupId>
               <artifactId>spring-boot-starter-actuator</artifactId>
           </dependency>
       </dependencies>

       <build>
           <plugins>
               <plugin>
                   <groupId>org.springframework.boot</groupId>
                   <artifactId>spring-boot-maven-plugin</artifactId>
               </plugin>
           </plugins>
       </build>
   </project>
   ```

3. **Create Model: `Student.java`**
   ```java
   package com.microservices.student.model;

   public class Student {
       private Long id;
       private String name;
       private String email;
       private String department;

       // Constructors
       public Student() {}

       public Student(Long id, String name, String email, String department) {
           this.id = id;
           this.name = name;
           this.email = email;
           this.department = department;
       }

       // Getters and Setters
       public Long getId() { return id; }
       public void setId(Long id) { this.id = id; }
       
       public String getName() { return name; }
       public void setName(String name) { this.name = name; }
       
       public String getEmail() { return email; }
       public void setEmail(String email) { this.email = email; }
       
       public String getDepartment() { return department; }
       public void setDepartment(String department) { this.department = department; }
   }
   ```

4. **Create DTO: `StudentEvent.java`**
   ```java
   package com.microservices.student.dto;

   public class StudentEvent {
       private String eventType;
       private Long studentId;
       private String studentName;
       private String studentEmail;
       private String message;

       // Constructors and Getters/Setters (similar to Student)
   }
   ```

5. **Create Service: `StudentService.java`**
   ```java
   package com.microservices.student.service;

   import com.microservices.student.model.Student;
   import org.springframework.stereotype.Service;
   import java.util.ArrayList;
   import java.util.List;
   import java.util.concurrent.atomic.AtomicLong;

   @Service
   public class StudentService {
       private final List<Student> students = new ArrayList<>();
       private final AtomicLong idGenerator = new AtomicLong(1);

       public Student createStudent(Student student) {
           student.setId(idGenerator.getAndIncrement());
           students.add(student);
           return student;
       }

       public Student getStudentById(Long id) {
           return students.stream()
                   .filter(s -> s.getId().equals(id))
                   .findFirst()
                   .orElse(null);
       }

       public List<Student> getAllStudents() {
           return new ArrayList<>(students);
       }

       // Update and Delete methods...
   }
   ```

6. **Create Controller: `StudentController.java`**
   ```java
   package com.microservices.student.controller;

   import com.microservices.student.model.Student;
   import com.microservices.student.service.StudentService;
   import com.microservices.student.service.StudentEventProducer;
   import org.springframework.beans.factory.annotation.Autowired;
   import org.springframework.http.HttpStatus;
   import org.springframework.http.ResponseEntity;
   import org.springframework.web.bind.annotation.*;

   @RestController
   @RequestMapping("/api/students")
   public class StudentController {
       @Autowired
       private StudentService studentService;
       
       @Autowired
       private StudentEventProducer eventProducer;

       @PostMapping
       public ResponseEntity<Student> createStudent(@RequestBody Student student) {
           Student created = studentService.createStudent(student);
           
           // Publish event to Kafka
           StudentEvent event = new StudentEvent(
               "STUDENT_CREATED",
               created.getId(),
               created.getName(),
               created.getEmail(),
               "New student created"
           );
           eventProducer.sendStudentEvent(event);
           
           return ResponseEntity.status(HttpStatus.CREATED).body(created);
       }

       @GetMapping
       public ResponseEntity<List<Student>> getAllStudents() {
           return ResponseEntity.ok(studentService.getAllStudents());
       }
       
       // Other endpoints...
   }
   ```

7. **Create Kafka Producer: `StudentEventProducer.java`**
   ```java
   package com.microservices.student.service;

   import com.microservices.student.dto.StudentEvent;
   import org.springframework.beans.factory.annotation.Autowired;
   import org.springframework.kafka.core.KafkaTemplate;
   import org.springframework.stereotype.Service;

   @Service
   public class StudentEventProducer {
       private static final String TOPIC = "student-events";

       @Autowired
       private KafkaTemplate<String, StudentEvent> kafkaTemplate;

       public void sendStudentEvent(StudentEvent event) {
           kafkaTemplate.send(TOPIC, event);
       }
   }
   ```

8. **Create Kafka Consumer: `CourseEventConsumer.java`**
   ```java
   package com.microservices.student.consumer;

   import com.microservices.student.dto.CourseEvent;
   import org.springframework.kafka.annotation.KafkaListener;
   import org.springframework.stereotype.Service;

   @Service
   public class CourseEventConsumer {
       @KafkaListener(topics = "course-events", groupId = "student-service-group")
       public void consumeCourseEvent(CourseEvent event) {
           System.out.println("Received course event: " + event.getEventType());
           // Process the event
       }
   }
   ```

9. **Create `application.yml`:**
   ```yaml
   server:
     port: 8081

   spring:
     application:
       name: student-service
     
     kafka:
       bootstrap-servers: localhost:9092
       producer:
         key-serializer: org.apache.kafka.common.serialization.StringSerializer
         value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
       consumer:
         group-id: student-service-group
         key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
         value-deserializer: org.springframework.kafka.support.serializer.JsonDeserializer
         properties:
           spring.json.trusted.packages: "*"

   eureka:
     client:
       service-url:
         defaultZone: http://localhost:8761/eureka/
       register-with-eureka: true
       fetch-registry: true
   ```

10. **Create Main Application: `StudentServiceApplication.java`**
    ```java
    package com.microservices.student;

    import org.springframework.boot.SpringApplication;
    import org.springframework.boot.autoconfigure.SpringBootApplication;

    @SpringBootApplication
    public class StudentServiceApplication {
        public static void main(String[] args) {
            SpringApplication.run(StudentServiceApplication.class, args);
        }
    }
    ```

---

### Step 4: Create Course Service

Follow the same pattern as Student Service, but:
- Change port to 8082
- Change service name to `course-service`
- Create `Course` model instead of `Student`
- Create `CourseController` instead of `StudentController`

---

### Step 5: Create API Gateway

1. **Create `api-gateway/pom.xml`:**
   ```xml
   <dependencies>
       <dependency>
           <groupId>org.springframework.cloud</groupId>
           <artifactId>spring-cloud-starter-gateway</artifactId>
       </dependency>
       <dependency>
           <groupId>org.springframework.cloud</groupId>
           <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
       </dependency>
   </dependencies>
   ```

2. **Create `application.yml`:**
   ```yaml
   server:
     port: 8080

   spring:
     application:
       name: api-gateway
     
     cloud:
       gateway:
         routes:
           - id: student-service
             uri: lb://student-service  # 'lb' means load-balanced
             predicates:
               - Path=/api/students/**
           - id: course-service
             uri: lb://course-service
             predicates:
               - Path=/api/courses/**

   eureka:
     client:
       service-url:
         defaultZone: http://localhost:8761/eureka/
   ```

---

### Step 6: Create Docker Compose for Kafka

Create `docker-compose.yml`:
```yaml
version: '3.8'

services:
  zookeeper:
    image: confluentinc/cp-zookeeper:latest
    container_name: zookeeper
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
      ZOOKEEPER_TICK_TIME: 2000
    ports:
      - "2181:2181"

  kafka:
    image: confluentinc/cp-kafka:latest
    container_name: kafka
    depends_on:
      - zookeeper
    ports:
      - "9092:9092"
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://localhost:9092
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1
```

---

## Understanding the Code

### Annotations Explained

1. **`@SpringBootApplication`**
   - Combines `@Configuration`, `@EnableAutoConfiguration`, and `@ComponentScan`
   - Makes this a Spring Boot application

2. **`@RestController`**
   - Combines `@Controller` and `@ResponseBody`
   - Methods return data directly (JSON), not view names

3. **`@RequestMapping("/api/students")`**
   - Maps all methods in this controller to `/api/students` path

4. **`@GetMapping`, `@PostMapping`, etc.**
   - Maps specific HTTP methods to methods

5. **`@Autowired`**
   - Spring automatically injects dependencies
   - No need to manually create objects

6. **`@KafkaListener`**
   - Listens to Kafka topics
   - Automatically called when message arrives

7. **`@Service`**
   - Marks a class as a service component
   - Spring manages its lifecycle

---

## Testing and Running

### Step 1: Start Kafka
```bash
docker compose up -d
```

### Step 2: Build Project
```bash
mvn clean install
```

### Step 3: Start Services (in order)
1. Eureka Server
2. Student Service
3. Course Service
4. API Gateway

### Step 4: Test
```bash
# Create a student
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","email":"alice@example.com","department":"CS"}'

# Get all students
curl http://localhost:8080/api/students
```

---

## Key Concepts to Remember

1. **Service Discovery:** Services register with Eureka, others find them by name
2. **API Gateway:** Single entry point, routes requests to appropriate services
3. **Kafka:** Asynchronous messaging, services communicate via events
4. **REST API:** HTTP-based communication (GET, POST, PUT, DELETE)
5. **Microservices:** Independent services that work together

---

## Common Issues and Solutions

1. **Port already in use:** Change port in `application.yml`
2. **Kafka connection error:** Make sure Docker is running
3. **Service not registering:** Start Eureka Server first
4. **404 errors:** Check API Gateway routing configuration

---

## Next Steps

1. Add a database (PostgreSQL, MySQL)
2. Add authentication (JWT tokens)
3. Add more services
4. Add monitoring (Prometheus, Grafana)
5. Deploy to cloud (AWS, Azure, GCP)

---

**Happy Learning!**


