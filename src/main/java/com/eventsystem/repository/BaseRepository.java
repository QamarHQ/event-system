package com.eventsystem.repository;

import com.eventsystem.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Shared JDBC helper that hands out a fresh connection.
 * Kept minimal so repository implementations stay light.
 */
public abstract class BaseRepository {

    protected Connection getConnection() throws SQLException {
        return DatabaseConfig.getConnection();
    }
}
