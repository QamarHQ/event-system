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
 * Database configuration and initialization for Postgres (default).
 * Uses env vars DB_URL / DB_USER / DB_PASSWORD when present.
 */
public final class DatabaseConfig {

    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/event_system";
    private static final String DEFAULT_USER = "postgres";
    private static final String DEFAULT_PASSWORD = "postgres";
    private static final String SCHEMA_PATH = "/db/schema.sql";
    private static boolean initialized = false;

    private DatabaseConfig() {
        // Utility class - prevent instantiation
    }

    /**
     * Get a new database connection.
     */
    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
        String user = System.getenv().getOrDefault("DB_USER", DEFAULT_USER);
        String password = System.getenv().getOrDefault("DB_PASSWORD", DEFAULT_PASSWORD);
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Initialize the database by executing schema.sql if present.
     * Safe to call multiple times.
     */
    public static synchronized void initializeDatabase() {
        if (initialized) {
            return;
        }

        try {
            String schemaSql = loadSchemaFromClasspath();
            if (schemaSql != null && !schemaSql.isBlank()) {
                executeSchema(schemaSql);
            }
            initialized = true;
            System.out.println("Database initialized (schema applied if provided).");
        } catch (IOException e) {
            // Log and continue; schema file may be absent
            System.err.println("Schema file not found: " + SCHEMA_PATH);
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
                return null;
            }
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        }
    }

    /**
     * Execute the schema SQL statements.
     */
    private static void executeSchema(String schemaSql) throws SQLException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            conn.setAutoCommit(false);

            String[] statements = schemaSql.split(";");
            for (String sql : statements) {
                String trimmed = sql.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("--")) {
                    try {
                        stmt.execute(trimmed);
                    } catch (SQLException e) {
                        System.err.println("Warning executing SQL statement: " + e.getMessage());
                    }
                }
            }

            conn.commit();
        }
    }

    public static boolean isInitialized() {
        return initialized;
    }

    static void resetInitialization() {
        initialized = false;
    }
}
