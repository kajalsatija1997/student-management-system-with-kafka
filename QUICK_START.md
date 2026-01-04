# Quick Start Guide

## Fastest Way to Run the Project

### Step 1: Start Kafka (Required First!)
```bash
docker-compose up -d
```

Wait 30 seconds for Kafka to fully start, then verify:
```bash
docker ps
```
You should see `zookeeper` and `kafka` containers running.

### Step 2: Build All Services
```bash
mvn clean install
```

### Step 3: Start Services (Open 4 Terminal Windows)

**Terminal 1 - Eureka Server:**
```bash
cd eureka-server && mvn spring-boot:run
```
 Wait for: "Started EurekaServerApplication"
 Open: http://localhost:8761

**Terminal 2 - Student Service:**
```bash
cd student-service && mvn spring-boot:run
```
 Wait for: "Started StudentServiceApplication"

**Terminal 3 - Course Service:**
```bash
cd course-service && mvn spring-boot:run
```
 Wait for: "Started CourseServiceApplication"

**Terminal 4 - API Gateway:**
```bash
cd api-gateway && mvn spring-boot:run
```
 Wait for: "Started ApiGatewayApplication"

### Step 4: Test It!

**Create a Student:**
```bash
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice",
    "email": "alice@example.com",
    "department": "CS"
  }'
```

**Check Eureka Dashboard:**
Open http://localhost:8761 - You should see all 3 services registered!

**Watch the Logs:**
- Check Student Service terminal - you'll see it published an event
- Check Course Service terminal - you'll see it received the event!

## Stopping Everything

```bash
# Stop all Spring Boot services (Ctrl+C in each terminal)
# Stop Kafka
docker-compose down
```

## Troubleshooting

**Kafka not connecting?**
- Make sure Docker is running
- Wait longer for Kafka to start (up to 1 minute)
- Check: `docker logs kafka`

**Service not registering with Eureka?**
- Make sure Eureka Server started first
- Check service logs for connection errors

**Port already in use?**
- Change the port in `application.yml` of that service

