package com.sms.model;

/**
 * Abstract class representing a person in the Student Management System.
 * Both Admin and Student inherit from Person.
 *
 * OOP Concepts Demonstrated:
 * - Inheritance: Extends BaseEntity (inherits id).
 * - Encapsulation: Private fields accessed via getters and setters.
 */
public abstract class Person extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String fullName;
    private String email;

    public Person() {
        super();
    }

    public Person(int id, String fullName, String email) {
        super(id);
        this.fullName = fullName;
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
