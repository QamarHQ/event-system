package com.eventsystem.service.impl;

import com.eventsystem.model.Role;
import com.eventsystem.model.User;
import com.eventsystem.repository.UserRepository;
import com.eventsystem.repository.jdbc.JdbcUserRepository;
import com.eventsystem.service.AuthService;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

/**
 * Default implementation of AuthService using BCrypt for password hashing.
 */
public class DefaultAuthService implements AuthService {

    private final UserRepository userRepository;

    public DefaultAuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean authenticate(String username, String password) {
        if (username == null || password == null) {
            return false;
        }

        // Get password hash from database
        String passwordHash = null;
        if (userRepository instanceof JdbcUserRepository) {
            passwordHash = ((JdbcUserRepository) userRepository).getPasswordHash(username);
        }

        if (passwordHash == null) {
            return false;
        }

        // Verify password using BCrypt
        return BCrypt.checkpw(password, passwordHash);
    }

    @Override
    public User getUserByUsername(String username) {
        if (username == null) {
            return null;
        }

        Optional<User> user = userRepository.findByUsername(username);
        return user.orElse(null);
    }

    @Override
    public boolean registerUser(String fullName, String email, String password, Role role) {
        if (fullName == null || email == null || password == null || role == null) {
            return false;
        }

        // Check if email already exists
        if (userRepository.emailExists(email)) {
            return false;
        }

        // Generate username from email (before @ symbol)
        String username = email.substring(0, email.indexOf('@'));
        
        // If username exists, append a number
        int counter = 1;
        String originalUsername = username;
        while (userRepository.usernameExists(username)) {
            username = originalUsername + counter;
            counter++;
        }

        // Hash the password using BCrypt
        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());

        // Create user object
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setUsername(username);
        user.setRole(role);

        // Save user with password hash
        try {
            if (userRepository instanceof JdbcUserRepository) {
                ((JdbcUserRepository) userRepository).createWithPasswordHash(user, passwordHash);
            } else {
                userRepository.create(user);
            }
            return true;
        } catch (Exception e) {
            System.err.println("Failed to register user: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean isEmailAvailable(String email) {
        if (email == null) {
            return false;
        }
        return !userRepository.emailExists(email);
    }

    @Override
    public boolean isUsernameAvailable(String username) {
        if (username == null) {
            return false;
        }
        return !userRepository.usernameExists(username);
    }
}
