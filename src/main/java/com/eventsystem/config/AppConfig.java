package com.eventsystem.config;

/**
 * Simple application configuration holder loaded from environment variables with defaults.
 */
public final class AppConfig {

    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;
    private final String mapsApiKey;

    private AppConfig(String dbUrl, String dbUser, String dbPassword, String mapsApiKey) {
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
        this.mapsApiKey = mapsApiKey;
    }

    public static AppConfig load() {
        // Default to a local SQLite file for developer convenience; can be overridden by env vars.
        String url = envOrDefault("DB_URL", "jdbc:sqlite:./data/event_system.db");
        String user = envOrDefault("DB_USER", "");
        String password = envOrDefault("DB_PASSWORD", "");
        String mapsKey = envOrDefault("MAPS_API_KEY", "REPLACE_WITH_API_KEY");
        return new AppConfig(url, user, password, mapsKey);
    }

    public String dbUrl() {
        return dbUrl;
    }

    public String dbUser() {
        return dbUser;
    }

    public String dbPassword() {
        return dbPassword;
    }

    public String mapsApiKey() {
        return mapsApiKey;
    }

    private static String envOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return value != null && !value.isBlank() ? value : defaultValue;
    }
}
