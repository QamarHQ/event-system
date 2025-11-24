package com.eventsystem.service.impl;

import com.eventsystem.model.Role;
import com.eventsystem.model.User;
import com.eventsystem.repository.UserRepository;
import com.eventsystem.service.AuthService;
import com.eventsystem.util.PasswordHasher;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * JDBC-backed authentication service.
 */
public class DefaultAuthService implements AuthService {

    private final UserRepository userRepository;

    public DefaultAuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<User> login(String email, String password) throws SQLException {
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isPresent() && PasswordHasher.matches(password, user.get().getPasswordHash())) {
            return user;
        }
        return Optional.empty();
    }

    @Override
    public User register(String fullName, String email, String password, boolean organizer) throws SQLException {
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(PasswordHasher.hash(password));
        user.setRole(organizer ? Role.ORGANIZER : Role.CUSTOMER);
        user.setCreatedAt(LocalDateTime.now());
        userRepository.create(user);
        return user;
    }
}
