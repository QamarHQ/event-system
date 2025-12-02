package com.eventsystem.model;

import java.time.LocalDateTime;

/**
 * Basic application user with an embedded role enum.
 */
public class User {

    public enum Role {
        CUSTOMER,
        ORGANIZER
    }

    private long id;
    private String fullName;
    private String email;
    private String username;
    private String passwordHash;
    private Role role;
    private LocalDateTime createdAt;

    public User() {
        // Default constructor for JavaFX / serialization
    }

    public User(String fullName,
                String email,
                String username,
                String passwordHash,
                Role role) {
        this.fullName = fullName;
        this.email = email;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.createdAt = LocalDateTime.now();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isOrganizer() {
        return role == Role.ORGANIZER;
    }

    @Override
    public String toString() {
        return fullName + " (" + email + ")";
    }
}
