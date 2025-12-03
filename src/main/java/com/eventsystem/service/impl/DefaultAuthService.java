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
        System.out.println("=== AUTHENTICATE DEBUG ===");
        System.out.println("Username/Email: " + username);
        System.out.println("Password length: " + (password != null ? password.length() : "null"));
        
        if (username == null || password == null) {
            System.out.println("Username or password is null");
            return false;
        }
        
        // Try to find user by username first
        Optional<User> user = userRepository.findByUsername(username);
        
        // If not found by username, try by email
        if (user.isEmpty() && userRepository instanceof JdbcUserRepository jdbcRepo) {
            user = jdbcRepo.findByEmail(username);
            System.out.println("Tried email lookup: " + user.isPresent());
        }
        
        System.out.println("User found: " + user.isPresent());
        if (user.isEmpty()) {
            System.out.println("User not found by username or email");
            return false;
        }

        if (userRepository instanceof JdbcUserRepository jdbcRepo) {
            // Use the actual username from the found user
            String actualUsername = user.get().getUsername();
            String hash = jdbcRepo.getPasswordHash(actualUsername);
            System.out.println("Password hash retrieved: " + (hash != null ? hash.substring(0, 20) + "..." : "null"));
            boolean matches = hash != null && BCrypt.checkpw(password, hash);
            System.out.println("Password matches: " + matches);
            return matches;
        }

        String stored = passwordStore.getOrDefault(username.toLowerCase(), "password");
        return password.equals(stored);
    }

    @Override
    public User getUserByUsername(String username) {
        if (username == null) {
            return null;
        }

        // Try username first
        Optional<User> user = userRepository.findByUsername(username);
        
        // If not found, try email
        if (user.isEmpty() && userRepository instanceof JdbcUserRepository jdbcRepo) {
            user = jdbcRepo.findByEmail(username);
        }
        
        return user.orElse(null);
    }

    @Override
    public boolean registerUser(String fullName, String email, String password, User.Role role) {
        System.out.println("=== REGISTER DEBUG ===");
        System.out.println("Full Name: " + fullName);
        System.out.println("Email: " + email);
        System.out.println("Password length: " + (password != null ? password.length() : "null"));
        System.out.println("Role: " + role);
        
        if (fullName == null || email == null || password == null || role == null) {
            System.out.println("Registration failed: null parameter");
            return false;
        }

        if (userRepository.emailExists(email)) {
            System.out.println("Registration failed: email exists");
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
        
        System.out.println("Generated username: " + candidate);

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setUsername(candidate);
        user.setRole(role);

        if (userRepository instanceof JdbcUserRepository jdbcRepo) {
            String hash = BCrypt.hashpw(password, BCrypt.gensalt());
            System.out.println("Generated BCrypt hash: " + hash.substring(0, 20) + "...");
            user.setPasswordHash(hash);
            jdbcRepo.createWithPasswordHash(user, hash);
            System.out.println("User created in database with ID: " + user.getId());
            
            // Verify it was saved correctly
            Optional<User> savedUser = userRepository.findByUsername(candidate);
            if (savedUser.isPresent()) {
                String savedHash = jdbcRepo.getPasswordHash(candidate);
                System.out.println("Verification - User found: " + savedUser.get().getUsername());
                System.out.println("Verification - Hash saved: " + (savedHash != null ? savedHash.substring(0, 20) + "..." : "null"));
                System.out.println("Verification - Password matches: " + BCrypt.checkpw(password, savedHash));
            } else {
                System.out.println("WARNING: User not found after creation!");
            }
        } else {
            userRepository.create(user);
            passwordStore.put(candidate.toLowerCase(), password);
        }
        System.out.println("Registration successful for: " + candidate);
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
