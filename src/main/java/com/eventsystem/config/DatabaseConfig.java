package com.eventsystem.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Builds JDBC connections for SQLite (default) or PostgreSQL based on application.properties values.
 */
public final class DatabaseConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseConfig.class);
    private static final String PROPERTIES_PATH = "/application.properties";

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream inputStream = DatabaseConfig.class.getResourceAsStream(PROPERTIES_PATH)) {
            if (inputStream == null) {
                LOGGER.warn("application.properties not found in resources; falling back to in-memory SQLite");
                setDefaults();
            } else {
                PROPERTIES.load(inputStream);
            }
        } catch (IOException ex) {
            LOGGER.error("Unable to load application properties; using defaults", ex);
            setDefaults();
        }
    }

    private DatabaseConfig() {
        // Utility class
    }

    public static Connection getConnection() throws SQLException {
        String driver = PROPERTIES.getProperty("db.driver", "sqlite");
        if ("postgres".equalsIgnoreCase(driver)) {
            return buildPostgresConnection();
        }
        return buildSqliteConnection();
    }

    private static Connection buildSqliteConnection() throws SQLException {
        String url = PROPERTIES.getProperty("db.sqlite.url", "jdbc:sqlite:./event-system.db");
        LOGGER.debug("Connecting to SQLite database at {}", url);
        return DriverManager.getConnection(url);
    }

    private static Connection buildPostgresConnection() throws SQLException {
        String url = PROPERTIES.getProperty("db.postgres.url");
        String user = PROPERTIES.getProperty("db.postgres.user");
        String password = PROPERTIES.getProperty("db.postgres.password");
        LOGGER.debug("Connecting to PostgreSQL database at {}", url);
        return DriverManager.getConnection(url, user, password);
    }

    private static void setDefaults() {
        PROPERTIES.setProperty("db.driver", "sqlite");
        PROPERTIES.setProperty("db.sqlite.url", "jdbc:sqlite:./event-system.db");
    }
}
