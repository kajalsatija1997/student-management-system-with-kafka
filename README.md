# Microservices Project with Kafka and Service Discovery

A beginner-friendly microservices project demonstrating:
- **Service Discovery** using Netflix Eureka
- **Message Queue** using Apache Kafka
- **API Gateway** using Spring Cloud Gateway
- **Inter-service Communication** via REST APIs and Kafka events

##  What are Microservices?

Microservices are a way of building applications as a collection of small, independent services. Each service:
- Runs in its own process
- Can be developed, deployed, and scaled independently
- Communicates with other services via APIs or messaging

### Why Microservices?
- **Scalability**: Scale individual services based on demand
- **Technology Diversity**: Use different technologies for different services
- **Fault Isolation**: If one service fails, others continue working
- **Team Autonomy**: Different teams can work on different services

##  Project Architecture

```
┌─────────────┐
│   Client    │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ API Gateway │ (Port 8080)
└──────┬──────┘
       │
       ├─────────────────┐
       ▼                 ▼
┌─────────────┐   ┌─────────────┐
│   Student   │   │   Course    │
│   Service   │   │   Service   │
│  (Port 8081)│   │  (Port 8082)│
└──────┬──────┘   └──────┬──────┘
       │                 │
       └────────┬────────┘
                │
                ▼
         ┌─────────────┐
         │    Kafka    │ (Port 9092)
         │  (Message   │
         │   Broker)   │
         └─────────────┘
                │
                ▼
         ┌─────────────┐
         │   Eureka    │ (Port 8761)
         │  (Service   │
         │  Discovery) │
         └─────────────┘
```

## Components Explained

### 1. **Eureka Server** (Service Discovery)
- **Port**: 8761
- **Purpose**: Acts as a registry for all microservices
- **How it works**: When services start, they register themselves with Eureka. Other services can discover and communicate with registered services by name instead of hardcoded URLs.
- **Access**: http://localhost:8761

### 2. **Student Service**
- **Port**: 8081
- **Purpose**: Manages student information
- **Features**:
  - REST API for CRUD operations
  - Publishes events to Kafka when students are created/updated
  - Listens to course events from Kafka

### 3. **Course Service**
- **Port**: 8082
- **Purpose**: Manages course information
- **Features**:
  - REST API for CRUD operations
  - Publishes events to Kafka when courses are created/updated
  - Listens to student events from Kafka

### 4. **API Gateway**
- **Port**: 8080
- **Purpose**: Single entry point for all client requests
- **Benefits**:
  - Clients don't need to know individual service URLs
  - Load balancing across service instances
  - Centralized authentication/authorization

### 5. **Kafka** (Message Broker)
- **Port**: 9092
- **Purpose**: Enables asynchronous communication between services
- **How it works**: Services publish events to Kafka topics. Other services subscribe to topics and receive events.
- **Benefits**:
  - Loose coupling between services
  - Services can continue working even if others are temporarily unavailable
  - Event-driven architecture

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose (for Kafka)

### Step 1: Start Kafka and Zookeeper

```bash
# Navigate to project directory
cd "Java projects/Microservices"

# Start Kafka and Zookeeper using Docker Compose
docker-compose up -d
```

Verify Kafka is running:
```bash
docker ps
```

### Step 2: Build the Project

```bash
# Build all modules
mvn clean install
```

### Step 3: Start Services in Order

**Terminal 1 - Start Eureka Server:**
```bash
cd eureka-server
mvn spring-boot:run
```
Wait for it to start, then visit: http://localhost:8761

**Terminal 2 - Start Student Service:**
```bash
cd student-service
mvn spring-boot:run
```

**Terminal 3 - Start Course Service:**
```bash
cd course-service
mvn spring-boot:run
```

**Terminal 4 - Start API Gateway:**
```bash
cd api-gateway
mvn spring-boot:run
```

### Step 4: Verify Services are Registered

1. Open http://localhost:8761 in your browser
2. You should see all services registered:
   - `STUDENT-SERVICE`
   - `COURSE-SERVICE`
   - `API-GATEWAY`

## Testing the Application

### 1. Create a Student (via API Gateway)

```bash
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "department": "Computer Science"
  }'
```

**What happens:**
- Request goes to API Gateway
- Gateway routes to Student Service
- Student Service creates the student
- Student Service publishes a "STUDENT_CREATED" event to Kafka
- Course Service receives the event (check its logs!)

### 2. Get All Students

```bash
curl http://localhost:8080/api/students
```

### 3. Create a Course

```bash
curl -X POST http://localhost:8080/api/courses \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Microservices Architecture",
    "code": "CS401",
    "instructor": "Dr. Smith",
    "credits": 3
  }'
```

**What happens:**
- Course Service creates the course
- Course Service publishes a "COURSE_CREATED" event to Kafka
- Student Service receives the event (check its logs!)

### 4. Get All Courses

```bash
curl http://localhost:8080/api/courses
```

## Key Concepts Explained

### Service Discovery
Instead of hardcoding URLs like `http://localhost:8081`, services use names like `student-service`. Eureka resolves the name to the actual URL. This allows:
- Multiple instances of the same service
- Dynamic service registration
- Load balancing

### Kafka Topics
- **student-events**: Events published by Student Service
- **course-events**: Events published by Course Service

### Event-Driven Communication
When a student is created:
1. Student Service creates the student
2. Publishes event to Kafka topic "student-events"
3. Course Service (and any other service listening) receives the event
4. Services can react to events without directly calling each other

## Monitoring

### Eureka Dashboard
- URL: http://localhost:8761
- Shows all registered services and their status

### Service Health Checks
- Student Service: http://localhost:8081/actuator/health
- Course Service: http://localhost:8082/actuator/health
- API Gateway: http://localhost:8080/actuator/health

## Learning Path

1. **Start Simple**: Understand each service individually
2. **Service Discovery**: See how services find each other via Eureka
3. **API Gateway**: Understand routing and load balancing
4. **Kafka Events**: See how services communicate asynchronously
5. **Event Flow**: Trace an event from creation to consumption

## Troubleshooting

### Kafka Connection Issues
- Ensure Docker containers are running: `docker ps`
- Check Kafka logs: `docker logs kafka`
- Verify Kafka is accessible: `telnet localhost 9092`

### Service Not Registering with Eureka
- Ensure Eureka Server is running first
- Check service logs for connection errors
- Verify `application.yml` has correct Eureka URL

### Port Already in Use
- Change port in `application.yml` if a port is already in use
- Or stop the service using that port

## Next Steps

1. **Add a Database**: Replace in-memory storage with a real database
2. **Add Authentication**: Implement JWT tokens in API Gateway
3. **Add More Services**: Create additional microservices
4. **Add Monitoring**: Integrate with Prometheus and Grafana
5. **Containerization**: Create Docker images for each service
6. **Kubernetes**: Deploy to Kubernetes for orchestration

## Contributing

This is a learning project. Feel free to:
- Add more features
- Improve documentation
- Fix bugs
- Add more examples

## License

This project is for educational purposes.

---

**Happy Learning!**

