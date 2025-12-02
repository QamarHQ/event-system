package com.eventsystem.service.impl;

import com.eventsystem.model.User;
import com.eventsystem.repository.UserRepository;
import com.eventsystem.repository.jdbc.JdbcUserRepository;
import com.eventsystem.service.AuthService;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AuthService that can work with JDBC (BCrypt) or fall back to an in-memory store for demos.
 */
public class DefaultAuthService implements AuthService {

    private final UserRepository userRepository;
    private final Map<String, String> passwordStore = new ConcurrentHashMap<>();

    public DefaultAuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean authenticate(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        Optional<User> user = userRepository.findByUsername(username);
        if (user.isEmpty()) {
            return false;
        }

        if (userRepository instanceof JdbcUserRepository jdbcRepo) {
            String hash = jdbcRepo.getPasswordHash(username);
            return hash != null && BCrypt.checkpw(password, hash);
        }

        String stored = passwordStore.getOrDefault(username.toLowerCase(), "password");
        return password.equals(stored);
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
    public boolean registerUser(String fullName, String email, String password, User.Role role) {
        if (fullName == null || email == null || password == null || role == null) {
            return false;
        }

        if (userRepository.emailExists(email)) {
            return false;
        }

        String username = email.substring(0, Math.max(email.indexOf('@'), 0)).isEmpty()
                ? email
                : email.substring(0, email.indexOf('@'));

        // Ensure username uniqueness
        int counter = 1;
        String candidate = username;
        while (userRepository.usernameExists(candidate)) {
            candidate = username + counter;
            counter++;
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setUsername(candidate);
        user.setRole(role);

        if (userRepository instanceof JdbcUserRepository jdbcRepo) {
            String hash = BCrypt.hashpw(password, BCrypt.gensalt());
            user.setPasswordHash(hash);
            jdbcRepo.createWithPasswordHash(user, hash);
        } else {
            userRepository.create(user);
            passwordStore.put(candidate.toLowerCase(), password);
        }
        return true;
    }

    @Override
    public boolean isEmailAvailable(String email) {
        return email != null && !userRepository.emailExists(email);
    }

    @Override
    public boolean isUsernameAvailable(String username) {
        return username != null && !userRepository.usernameExists(username);
    }
}
