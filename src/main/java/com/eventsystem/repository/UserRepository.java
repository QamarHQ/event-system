package com.eventsystem.repository;

import com.eventsystem.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User persistence - implemented by database team.
 * 
 * IMPLEMENTATION STATUS:
 * - ✅ Created JdbcUserRepository with JDBC implementation
 * - ✅ Users table schema with all required fields
 * - ✅ BCrypt password hashing in DefaultAuthService
 * - ✅ Unique constraints on email in database
 * - ✅ Indexes created for email and username
 * - ✅ PreparedStatements for SQL injection protection
 * - ✅ DatabaseConfig handles connections and transactions
 * - ✅ Exception handling in repository implementation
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
