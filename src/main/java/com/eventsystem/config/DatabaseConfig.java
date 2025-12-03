package com.eventsystem.config;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.util.stream.Collectors;

/**
 * Database configuration and initialization. Defaults to a local SQLite file for
 * quick developer runs. Uses env vars DB_URL / DB_USER / DB_PASSWORD when present
 * to override the connection (can point to another JDBC database if desired).
 */
public final class DatabaseConfig {

    // default to a local SQLite file for quick developer runs
    private static String dbUrl = "jdbc:sqlite:./data/event_system.db";
    private static String dbUser = "";
    private static String dbPassword = "";
    private static final String SCHEMA_PATH = "/db/schema.sql";
    private static boolean initialized = false;
    private static HikariDataSource dataSource;

    private DatabaseConfig() {
        // Utility class - prevent instantiation
    }
    
    static {
        // Ensure data directory exists on class load
        ensureDataDirectoryExists();
    }
    
    private static void ensureDataDirectoryExists() {
        File dataDir = new File("./data");
        if (!dataDir.exists()) {
            if (dataDir.mkdirs()) {
                System.out.println("Created data directory: " + dataDir.getAbsolutePath());
            }
        }
    }

    public static void configure(AppConfig config) {
        if (config != null) {
            dbUrl = config.dbUrl();
            dbUser = config.dbUser();
            dbPassword = config.dbPassword();
        }
    }

    /**
     * Get a new database connection.
     */
    public static Connection getConnection() throws SQLException {
        // Prefer DataSource if configured
        if (dataSource != null) {
            Connection conn = dataSource.getConnection();
            // Configure SQLite for better concurrency
            if (dbUrl.startsWith("jdbc:sqlite:")) {
                configureSQLiteConnection(conn);
            }
            return conn;
        }

        Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
        // Configure SQLite for better concurrency
        if (dbUrl.startsWith("jdbc:sqlite:")) {
            configureSQLiteConnection(conn);
        }
        return conn;
    }
    
    /**
     * Configure SQLite-specific settings for better concurrent access.
     */
    private static void configureSQLiteConnection(Connection conn) throws SQLException {
        try (var stmt = conn.createStatement()) {
            // Enable WAL mode for better concurrent access
            stmt.execute("PRAGMA journal_mode=WAL");
            // Set busy timeout to 30 seconds (retry if locked)
            stmt.execute("PRAGMA busy_timeout=30000");
            // Enable foreign keys
            stmt.execute("PRAGMA foreign_keys=ON");
        }
    }

    /**
     * Return a DataSource backed by HikariCP. Initializes it lazily.
     */
    public static synchronized DataSource getDataSource() {
        if (dataSource != null) {
            return dataSource;
        }

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(dbUrl);
        if (dbUser != null && !dbUser.isBlank()) {
            config.setUsername(dbUser);
        }
        if (dbPassword != null && !dbPassword.isBlank()) {
            config.setPassword(dbPassword);
        }

        // reasonable defaults for a desktop app
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(1);
        config.setConnectionTimeout(30000);
        config.setPoolName("EventSystemPool");

        dataSource = new HikariDataSource(config);
        return dataSource;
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

            // Debug: show schema content preview
            if (schemaSql != null) {
                System.out.println("Loaded schema length: " + schemaSql.length());
                int previewLen = Math.min(schemaSql.length(), 2000);
                System.out.println("Schema preview:\n" + schemaSql.substring(0, previewLen));
            }

            conn.setAutoCommit(false);

            // Parse SQL statements properly - handle comments and multi-line statements
            String[] lines = schemaSql.split("\n");
            StringBuilder currentStatement = new StringBuilder();
            
            for (String line : lines) {
                String trimmedLine = line.trim();
                
                // Skip empty lines and comment-only lines
                if (trimmedLine.isEmpty() || trimmedLine.startsWith("--")) {
                    continue;
                }
                
                // Remove inline comments
                int commentIndex = trimmedLine.indexOf("--");
                if (commentIndex > 0) {
                    trimmedLine = trimmedLine.substring(0, commentIndex).trim();
                }
                
                currentStatement.append(trimmedLine).append(" ");
                
                // Check if statement is complete (ends with semicolon)
                if (trimmedLine.endsWith(";")) {
                    String statement = currentStatement.toString().trim();
                    if (!statement.isEmpty()) {
                        String preview = statement.length() > 200 ? statement.substring(0, 200) + "..." : statement;
                        System.out.println("Executing SQL: " + preview);
                        try {
                            stmt.execute(statement);
                        } catch (SQLException e) {
                            System.err.println("Error executing SQL: " + e.getMessage());
                            System.err.println("Failed SQL: " + preview);
                            // Don't throw - continue with other statements
                        }
                    }
                    currentStatement.setLength(0); // Clear for next statement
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
