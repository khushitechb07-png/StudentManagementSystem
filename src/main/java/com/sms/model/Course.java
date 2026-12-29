package com.sms.model;

import java.sql.Timestamp;

/**
 * Model class representing an academic Course.
 * Maps to the `courses` table in MySQL.
 *
 * OOP Concepts Demonstrated:
 * - Inheritance: Extends BaseEntity.
 * - Encapsulation: Private fields with public getters/setters.
 * - Polymorphism: Overrides getDisplayLabel() and toString().
 */
public class Course extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String courseCode;
    private String courseName;
    private String duration;
    private String description;
    private int studentCount; // Populated by aggregate JOIN query
    private Timestamp createdAt;

    public Course() {
        super();
    }

    public Course(int id, String courseCode, String courseName, String duration, String description) {
        super(id);
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.duration = duration;
        this.description = description;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(int studentCount) {
        this.studentCount = studentCount;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String getDisplayLabel() {
        return courseCode + " - " + courseName;
    }

    @Override
    public String toString() {
        return "Course{id=" + id + ", courseCode='" + courseCode + "', courseName='" + courseName + "', duration='" + duration + "'}";
    }
}
