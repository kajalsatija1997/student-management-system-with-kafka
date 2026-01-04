package com.microservices.student.controller;

import com.microservices.student.dto.StudentEvent;
import com.microservices.student.model.Student;
import com.microservices.student.service.StudentService;
import com.microservices.student.service.StudentEventProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Student Controller - REST API Endpoints
 * 
 * This controller exposes HTTP endpoints for student operations.
 * When students are created/updated, it also publishes events to Kafka.
 */
@RestController
@RequestMapping("/api/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private StudentEventProducer eventProducer;

    /**
     * Create a new student
     * POST /api/students
     */
    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        Student created = studentService.createStudent(student);
        
        // Publish event to Kafka
        StudentEvent event = new StudentEvent(
            "STUDENT_CREATED",
            created.getId(),
            created.getName(),
            created.getEmail(),
            "New student " + created.getName() + " has been created"
        );
        eventProducer.sendStudentEvent(event);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Get all students
     * GET /api/students
     */
    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    /**
     * Get student by ID
     * GET /api/students/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        Student student = studentService.getStudentById(id);
        if (student != null) {
            return ResponseEntity.ok(student);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Update a student
     * PUT /api/students/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @RequestBody Student student) {
        Student updated = studentService.updateStudent(id, student);
        if (updated != null) {
            // Publish event to Kafka
            StudentEvent event = new StudentEvent(
                "STUDENT_UPDATED",
                updated.getId(),
                updated.getName(),
                updated.getEmail(),
                "Student " + updated.getName() + " has been updated"
            );
            eventProducer.sendStudentEvent(event);
            
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Delete a student
     * DELETE /api/students/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}

