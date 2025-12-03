package com.eventsystem.config;

import com.eventsystem.model.User;

/**
 * Manages the currently logged-in user session.
 */
public final class SessionManager {

    private static User currentUser;

    private SessionManager() {
        // Utility class
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static void logout() {
        currentUser = null;
    }

    public static void clearCurrentUser() {
        currentUser = null;
    }

    public static boolean isOrganizer() {
        return currentUser != null && currentUser.getRole() == User.Role.ORGANIZER;
    }

    public static boolean isCustomer() {
        return currentUser != null && currentUser.getRole() == User.Role.CUSTOMER;
    }
}
