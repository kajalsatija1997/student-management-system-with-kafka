# Postman Test Collection - Microservices APIs

## Quick Curl Commands

### Create a Student

```bash
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","email":"alice@example.com","department":"Computer Science"}'
```

### Get All Students

```bash
curl http://localhost:8080/api/students
```

### Get Student by ID

```bash
curl http://localhost:8080/api/students/1
```

### Update Student

```bash
curl -X PUT http://localhost:8080/api/students/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice Updated","email":"alice.updated@example.com","department":"CS"}'
```

### Delete Student

```bash
curl -X DELETE http://localhost:8080/api/students/1
```

---

## How to Use in Postman

### Create Student Request

1. **Method:** `POST`
2. **URL:** `http://localhost:8080/api/students`
3. **Headers:**
   - Key: `Content-Type`
   - Value: `application/json`
4. **Body:**
   - Select **raw** and **JSON**
   - Paste this:
   ```json
   {
     "name": "Alice",
     "email": "alice@example.com",
     "department": "Computer Science"
   }
   ```
5. Click **Send**

**Expected Response (201 Created):**
```json
{
  "id": 1,
  "name": "Alice",
  "email": "alice@example.com",
  "department": "Computer Science"
}
```

---

### Get All Students

1. **Method:** `GET`
2. **URL:** `http://localhost:8080/api/students`
3. Click **Send**

**Expected Response (200 OK):**
```json
[
  {
    "id": 1,
    "name": "Alice",
    "email": "alice@example.com",
    "department": "Computer Science"
  }
]
```

---

### Get Student by ID

1. **Method:** `GET`
2. **URL:** `http://localhost:8080/api/students/1`
3. Click **Send**

---

### Update Student

1. **Method:** `PUT`
2. **URL:** `http://localhost:8080/api/students/1`
3. **Headers:**
   - `Content-Type: application/json`
4. **Body (raw JSON):**
   ```json
   {
     "name": "Alice Updated",
     "email": "alice.updated@example.com",
     "department": "CS"
   }
   ```
5. Click **Send**

---

### Delete Student

1. **Method:** `DELETE`
2. **URL:** `http://localhost:8080/api/students/1`
3. Click **Send**

**Expected Response:** 204 No Content

---

## Course API Endpoints

### Create Course

**Postman:**
- **Method:** `POST`
- **URL:** `http://localhost:8080/api/courses`
- **Headers:** `Content-Type: application/json`
- **Body:**
  ```json
  {
    "name": "Microservices Architecture",
    "code": "CS401",
    "instructor": "Dr. Smith",
    "credits": 3
  }
  ```

**Curl:**
```bash
curl -X POST http://localhost:8080/api/courses \
  -H "Content-Type: application/json" \
  -d '{"name":"Microservices Architecture","code":"CS401","instructor":"Dr. Smith","credits":3}'
```

### Get All Courses

**Postman:**
- **Method:** `GET`
- **URL:** `http://localhost:8080/api/courses`

**Curl:**
```bash
curl http://localhost:8080/api/courses
```

---

## Testing Checklist

- [ ] Create a student → Should return 201 with student data
- [ ] Get all students → Should return array with your student
- [ ] Get student by ID → Should return specific student
- [ ] Update student → Should return updated student
- [ ] Create a course → Should return 201 with course data
- [ ] Get all courses → Should return array with your course
- [ ] Check Kafka UI → Should see events in `student-events` and `course-events` topics

---

## What to Watch

### After Creating a Student:

1. **Check Postman Response** - Should show created student with ID
2. **Check Kafka UI** (http://localhost:8089):
   - Go to `student-events` topic
   - Click "Messages" tab
   - You should see a `STUDENT_CREATED` event!
3. **Check Course Service Logs** in IntelliJ:
   - Should show: "Course Service received student event"

### After Creating a Course:

1. **Check Postman Response** - Should show created course
2. **Check Kafka UI**:
   - Go to `course-events` topic
   - Should see `COURSE_CREATED` event
3. **Check Student Service Logs** in IntelliJ:
   - Should show: "Student Service received course event"

---

## Complete Test Sequence

1. **Create Student 1:**
   ```json
   {
     "name": "John Doe",
     "email": "john@example.com",
     "department": "Computer Science"
   }
   ```

2. **Create Student 2:**
   ```json
   {
     "name": "Jane Smith",
     "email": "jane@example.com",
     "department": "Mathematics"
   }
   ```

3. **Get All Students** - Should see both

4. **Create Course:**
   ```json
   {
     "name": "Microservices Architecture",
     "code": "CS401",
     "instructor": "Dr. Smith",
     "credits": 3
   }
   ```

5. **Check Kafka UI** - Should see events for all operations

---

**Happy Testing!**

