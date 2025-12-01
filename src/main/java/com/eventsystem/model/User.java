package com.eventsystem.model;

/**
 * User model for frontend display - backend team handles persistence details.
 */
public class User {

    private long id;
    private String fullName;
    private String email;
    private String username;
    private Role role;

    public User() {
        // Default constructor for JavaFX
    }

    public User(long id, String fullName, String email, String username, Role role) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.username = username;
        this.role = role;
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

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return fullName + " (" + email + ")";
    }
}
