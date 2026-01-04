package com.microservices.course.service;

import com.microservices.course.model.Course;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Course Service - Business Logic
 */
@Service
public class CourseService {

    private final List<Course> courses = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Course createCourse(Course course) {
        course.setId(idGenerator.getAndIncrement());
        courses.add(course);
        return course;
    }

    public Course getCourseById(Long id) {
        return courses.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public List<Course> getAllCourses() {
        return new ArrayList<>(courses);
    }

    public Course updateCourse(Long id, Course course) {
        Course existing = getCourseById(id);
        if (existing != null) {
            existing.setName(course.getName());
            existing.setCode(course.getCode());
            existing.setInstructor(course.getInstructor());
            existing.setCredits(course.getCredits());
            return existing;
        }
        return null;
    }

    public void deleteCourse(Long id) {
        courses.removeIf(c -> c.getId().equals(id));
    }
}

