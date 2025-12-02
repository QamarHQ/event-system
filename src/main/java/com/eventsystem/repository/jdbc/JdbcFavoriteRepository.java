package com.eventsystem.repository.jdbc;

import com.eventsystem.model.Favorite;
import com.eventsystem.repository.BaseRepository;
import com.eventsystem.repository.FavoriteRepository;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of FavoriteRepository using SQLite.
 */
public class JdbcFavoriteRepository extends BaseRepository implements FavoriteRepository {

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Override
    public void save(Favorite favorite) throws SQLException {
        String sql = "INSERT OR IGNORE INTO favorites (user_id, event_id, created_at) VALUES (?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, favorite.getCustomerId());
            stmt.setLong(2, favorite.getEventId());
            
            LocalDateTime createdAt = favorite.getCreatedAt() != null ? 
                favorite.getCreatedAt() : LocalDateTime.now();
            stmt.setString(3, createdAt.format(ISO_FORMATTER));
            
            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(long customerId, long eventId) throws SQLException {
        String sql = "DELETE FROM favorites WHERE user_id = ? AND event_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, customerId);
            stmt.setLong(2, eventId);
            stmt.executeUpdate();
        }
    }

    @Override
    public List<Favorite> findByCustomer(long customerId) throws SQLException {
        String sql = "SELECT user_id, event_id, created_at FROM favorites WHERE user_id = ? " +
                     "ORDER BY created_at DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, customerId);
            return findFavoritesByPreparedStatement(stmt);
        }
    }

    /**
     * Check if an event is favorited by a customer.
     */
    public boolean isFavorite(long customerId, long eventId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM favorites WHERE user_id = ? AND event_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, customerId);
            stmt.setLong(2, eventId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        
        return false;
    }

    /**
     * Helper method to execute a prepared statement and return list of favorites.
     */
    private List<Favorite> findFavoritesByPreparedStatement(PreparedStatement stmt) throws SQLException {
        List<Favorite> favorites = new ArrayList<>();
        
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                favorites.add(mapRowToFavorite(rs));
            }
        }
        
        return favorites;
    }

    /**
     * Map a result set row to a Favorite object.
     */
    private Favorite mapRowToFavorite(ResultSet rs) throws SQLException {
        Favorite favorite = new Favorite();
        favorite.setCustomerId(rs.getLong("user_id"));
        favorite.setEventId(rs.getLong("event_id"));
        
        // Parse created_at from ISO format
        String createdAtStr = rs.getString("created_at");
        if (createdAtStr != null) {
            favorite.setCreatedAt(LocalDateTime.parse(createdAtStr, ISO_FORMATTER));
        }
        
        return favorite;
    }
}
