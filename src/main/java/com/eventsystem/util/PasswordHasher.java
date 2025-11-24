package com.eventsystem.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Wraps BCrypt usage for hashing and verifying credentials.
 */
public final class PasswordHasher {

    private PasswordHasher() {
        // Utility class
    }

    public static String hash(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }

    public static boolean matches(String plainPassword, String hashedPassword) {
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }
}
