package com.eventsystem.service;

import com.eventsystem.model.User;

/**
 * Service interface for authentication - implemented by backend team.
 * Frontend controllers call these methods.
 */
public interface AuthService {

    boolean authenticate(String username, String password);

    User getUserByUsername(String username);

    boolean registerUser(String fullName, String email, String password, User.Role role);

    boolean isEmailAvailable(String email);

    boolean isUsernameAvailable(String username);

    default boolean register(String fullName, String email, String password, boolean isOrganizer) {
        User.Role role = isOrganizer ? User.Role.ORGANIZER : User.Role.CUSTOMER;
        return registerUser(fullName, email, password, role);
    }
}
