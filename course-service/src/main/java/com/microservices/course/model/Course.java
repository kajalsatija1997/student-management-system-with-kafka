package com.microservices.course.model;

/**
 * Course Entity
 */
public class Course {
    private Long id;
    private String name;
    private String code;
    private String instructor;
    private Integer credits;

    public Course() {
    }

    public Course(Long id, String name, String code, String instructor, Integer credits) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.instructor = instructor;
        this.credits = credits;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getInstructor() {
        return instructor;
    }

    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }

    public Integer getCredits() {
        return credits;
    }

    public void setCredits(Integer credits) {
        this.credits = credits;
    }
}

