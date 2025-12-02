package com.eventsystem.service;

import com.eventsystem.model.User;
import com.eventsystem.model.Role;

/**
 * Service interface for authentication - implemented by backend team.
 * Frontend controllers call these methods.
 * 
 * BACKEND TEAM RESPONSIBILITIES:
 * - TODO: Create AuthServiceImpl class
 * - TODO: Implement password hashing (BCrypt or similar)
 * - TODO: Add session management for logged-in users
 * - TODO: Implement email validation and uniqueness checks
 * - TODO: Add role-based authorization logic
 * - TODO: Integrate with UserRepository for database operations
 * - TODO: Handle login rate limiting and security
 */
public interface AuthService {

    // Authentication methods
    boolean authenticate(String username, String password);
    User getUserByUsername(String username);
    
    // Registration methods  
    boolean registerUser(String fullName, String email, String password, Role role);
    boolean isEmailAvailable(String email);
    boolean isUsernameAvailable(String username);
    
    // Adapter method for boolean-based registration
    default boolean register(String fullName, String email, String password, boolean isOrganizer) {
        Role role = isOrganizer ? Role.ORGANIZER : Role.CUSTOMER;
        return registerUser(fullName, email, password, role);
    }
}
