package com.sms.model;

import java.sql.Date;

/**
 * Model class representing a Student.
 * Maps to the `students` table in MySQL.
 *
 * OOP Concepts Demonstrated:
 * - Inheritance: Extends Person (which extends BaseEntity).
 * - Encapsulation: Private attributes with public getters and setters.
 * - Polymorphism: Overrides getDisplayLabel() and toString().
 */
public class Student extends Person {

    private static final long serialVersionUID = 1L;

    private String rollNumber;
    private String phone;
    private String gender;
    private int courseId;
    private String courseCode;   // Joined from courses table for display
    private String courseName;   // Joined from courses table for display
    private String address;
    private Date registrationDate;

    public Student() {
        super();
    }

    public Student(int id, String fullName, String rollNumber, String email,
                   String phone, String gender, int courseId, String address, Date registrationDate) {
        super(id, fullName, email);
        this.rollNumber = rollNumber;
        this.phone = phone;
        this.gender = gender;
        this.courseId = courseId;
        this.address = address;
        this.registrationDate = registrationDate;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Date getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(Date registrationDate) {
        this.registrationDate = registrationDate;
    }

    /**
     * Computes initials (up to 2 letters) for avatar circles in the UI.
     */
    public String getInitials() {
        String name = getFullName();
        if (name == null || name.trim().isEmpty()) {
            return "ST";
        }
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }

    @Override
    public String getDisplayLabel() {
        return rollNumber + " - " + getFullName();
    }

    @Override
    public String toString() {
        return "Student{id=" + id + ", rollNumber='" + rollNumber + "', fullName='" + getFullName() + "', courseId=" + courseId + "}";
    }
}
