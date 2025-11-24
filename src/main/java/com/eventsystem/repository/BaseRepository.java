package com.eventsystem.repository;

import com.eventsystem.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Provides shared JDBC connection helper for repositories.
 */
public abstract class BaseRepository {

    protected Connection getConnection() throws SQLException {
        return DatabaseConfig.getConnection();
    }
}
