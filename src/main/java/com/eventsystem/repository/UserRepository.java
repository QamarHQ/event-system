package com.eventsystem.repository;

import com.eventsystem.model.User;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Handles persistence operations for user accounts.
 */
public interface UserRepository {

    void create(User user) throws SQLException;

    Optional<User> findByEmail(String email) throws SQLException;

    List<User> findAllOrganizers() throws SQLException;

    List<User> findAllCustomers() throws SQLException;
}
