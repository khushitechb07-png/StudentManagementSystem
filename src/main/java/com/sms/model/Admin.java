package com.sms.model;

import java.sql.Timestamp;

/**
 * Model class representing an Administrator user who can log in to SMS.
 * Maps to the `admin` table in MySQL.
 *
 * OOP Concepts Demonstrated:
 * - Inheritance: Extends Person (which extends BaseEntity).
 * - Polymorphism: Overrides getDisplayLabel() and toString().
 */
public class Admin extends Person {

    private static final long serialVersionUID = 1L;

    private String username;
    private String passwordHash;
    private String role;
    private Timestamp createdAt;

    public Admin() {
        super();
    }

    public Admin(int id, String username, String passwordHash, String fullName, String email, String role) {
        super(id, fullName, email);
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String getDisplayLabel() {
        return getFullName() + " (" + username + ")";
    }

    @Override
    public String toString() {
        return "Admin{id=" + id + ", username='" + username + "', fullName='" + getFullName() + "', role='" + role + "'}";
    }
}
