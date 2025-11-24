package com.eventsystem.service;

import com.eventsystem.model.User;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Handles registration and login logic.
 */
public interface AuthService {

    Optional<User> login(String email, String password) throws SQLException;

    User register(String fullName, String email, String password, boolean organizer) throws SQLException;
}
