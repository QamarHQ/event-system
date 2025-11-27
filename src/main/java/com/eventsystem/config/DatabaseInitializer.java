package com.eventsystem.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Initializes the database schema on application startup.
 */
public final class DatabaseInitializer {

    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseInitializer.class);
    private static final String SCHEMA_PATH = "/sql/schema.sql";
    private static boolean initialized = false;

    private DatabaseInitializer() {
        // Utility class
    }

    public static void initialize() {
        if (initialized) {
            LOGGER.debug("Database already initialized");
            return;
        }

        try (Connection connection = DatabaseConfig.getConnection()) {
            String schema = loadSchema();
            executeSqlScript(connection, schema);
            initialized = true;
            LOGGER.info("Database schema initialized successfully");
        } catch (SQLException | IOException ex) {
            LOGGER.error("Failed to initialize database schema", ex);
            throw new RuntimeException("Database initialization failed", ex);
        }
    }

    private static String loadSchema() throws IOException {
        try (InputStream inputStream = DatabaseInitializer.class.getResourceAsStream(SCHEMA_PATH)) {
            if (inputStream == null) {
                throw new IOException("Schema file not found: " + SCHEMA_PATH);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        }
    }

    private static void executeSqlScript(Connection connection, String script) throws SQLException {
        String[] statements = script.split(";");
        try (Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                String trimmed = sql.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("--")) {
                    statement.execute(trimmed);
                }
            }
        }
    }
}
