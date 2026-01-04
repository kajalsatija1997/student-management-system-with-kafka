package com.microservices.course.controller;

import com.microservices.course.dto.CourseEvent;
import com.microservices.course.model.Course;
import com.microservices.course.service.CourseService;
import com.microservices.course.service.CourseEventProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Course Controller - REST API Endpoints
 */
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private CourseEventProducer eventProducer;

    @PostMapping
    public ResponseEntity<Course> createCourse(@RequestBody Course course) {
        Course created = courseService.createCourse(course);
        
        // Publish event to Kafka
        CourseEvent event = new CourseEvent(
            "COURSE_CREATED",
            created.getId(),
            created.getName(),
            "New course " + created.getName() + " has been created"
        );
        eventProducer.sendCourseEvent(event);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(courseService.getAllCourses());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(@PathVariable Long id) {
        Course course = courseService.getCourseById(id);
        if (course != null) {
            return ResponseEntity.ok(course);
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Course> updateCourse(@PathVariable Long id, @RequestBody Course course) {
        Course updated = courseService.updateCourse(id, course);
        if (updated != null) {
            CourseEvent event = new CourseEvent(
                "COURSE_UPDATED",
                updated.getId(),
                updated.getName(),
                "Course " + updated.getName() + " has been updated"
            );
            eventProducer.sendCourseEvent(event);
            
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }
}

