package com.eventsystem.repository;

import com.eventsystem.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User persistence - implemented by database team.
 * 
 * DATABASE TEAM RESPONSIBILITIES:
 * - TODO: Create UserRepositoryImpl class with JDBC implementation
 * - TODO: Design Users table schema (id, username, email, password_hash, role, created_at)
 * - TODO: Implement password hashing storage (BCrypt)
 * - TODO: Add unique constraints on email/username
 * - TODO: Create indexes for performance (email, username)
 * - TODO: Implement proper SQL injection protection
 * - TODO: Add connection pooling and transaction management
 * - TODO: Handle database exceptions and connection failures
 */
public interface UserRepository {

    // User CRUD operations
    void create(User user);
    Optional<User> findById(long id);
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    void update(User user);
    void delete(long userId);

    // User queries
    List<User> findAllOrganizers();
    List<User> findAllCustomers();
    boolean emailExists(String email);
    boolean usernameExists(String username);
}
