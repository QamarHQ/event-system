package com.eventsystem.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Database configuration and initialization for SQLite.
 * Provides connection management and schema initialization.
 */
public final class DatabaseConfig {

    private static final String JDBC_URL = "jdbc:sqlite:event-system.db";
    private static final String SCHEMA_PATH = "/db/schema.sql";
    private static boolean initialized = false;

    private DatabaseConfig() {
        // Utility class - prevent instantiation
    }

    /**
     * Get a new database connection.
     * 
     * @return A new connection to the SQLite database
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(JDBC_URL);
        // Enable foreign key constraints for this connection
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    /**
     * Initialize the database by executing schema.sql.
     * This method is idempotent - safe to call multiple times.
     * Uses CREATE TABLE IF NOT EXISTS and INSERT OR IGNORE.
     */
    public static synchronized void initializeDatabase() {
        if (initialized) {
            return;
        }

        try {
            String schemaSql = loadSchemaFromClasspath();
            executeSchema(schemaSql);
            initialized = true;
            System.out.println("Database initialized successfully from schema.sql");
        } catch (IOException e) {
            throw new RuntimeException("Failed to load database schema from classpath: " + SCHEMA_PATH, e);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database schema", e);
        }
    }

    /**
     * Load the schema.sql file from the classpath.
     */
    private static String loadSchemaFromClasspath() throws IOException {
        try (InputStream inputStream = DatabaseConfig.class.getResourceAsStream(SCHEMA_PATH)) {
            if (inputStream == null) {
                throw new IOException("Schema file not found: " + SCHEMA_PATH);
            }
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        }
    }

    /**
     * Execute the schema SQL statements.
     * SQLite allows multiple statements separated by semicolons.
     */
    private static void executeSchema(String schemaSql) throws SQLException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // SQLite supports executing multiple statements in one call
            // Split by semicolon and execute each statement
            String[] statements = schemaSql.split(";");
            
            for (String sql : statements) {
                String trimmed = sql.trim();
                // Skip empty statements and comments
                if (!trimmed.isEmpty() && !trimmed.startsWith("--")) {
                    try {
                        stmt.execute(trimmed);
                    } catch (SQLException e) {
                        // Log but continue - some statements may fail on re-run (e.g., INSERT OR IGNORE)
                        System.err.println("Warning executing SQL statement: " + e.getMessage());
                    }
                }
            }
            
            conn.commit();
        }
    }

    /**
     * Check if database has been initialized.
     */
    public static boolean isInitialized() {
        return initialized;
    }

    /**
     * Reset initialization flag (useful for testing).
     */
    static void resetInitialization() {
        initialized = false;
    }
}
