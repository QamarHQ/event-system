package com.eventsystem.repository.jdbc;

import com.eventsystem.model.Favorite;
import com.eventsystem.repository.BaseRepository;
import com.eventsystem.repository.FavoriteRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Minimal JDBC-backed favorites repository (works with SQLite).
 */
public class JdbcFavoriteRepository extends BaseRepository implements FavoriteRepository {

    @Override
    public void save(Favorite favorite) throws SQLException {
        String sql = """
                INSERT INTO favorites (user_id, event_id, created_at)
                VALUES (?, ?, ?)
                ON CONFLICT (user_id, event_id) DO NOTHING
                """;

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, favorite.getCustomerId());
            stmt.setLong(2, favorite.getEventId());
            stmt.setTimestamp(3, Timestamp.valueOf(
                    favorite.getCreatedAt() != null ? favorite.getCreatedAt() : LocalDateTime.now()));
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
        String sql = """
                SELECT user_id, event_id, created_at
                FROM favorites
                WHERE user_id = ?
                ORDER BY created_at DESC
                """;
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, customerId);
            return mapResults(stmt);
        }
    }

    public boolean isFavorite(long customerId, long eventId) throws SQLException {
        String sql = "SELECT 1 FROM favorites WHERE user_id = ? AND event_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, customerId);
            stmt.setLong(2, eventId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private List<Favorite> mapResults(PreparedStatement stmt) throws SQLException {
        List<Favorite> favorites = new ArrayList<>();
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                favorites.add(mapRow(rs));
            }
        }
        return favorites;
    }

    private Favorite mapRow(ResultSet rs) throws SQLException {
        Favorite favorite = new Favorite();
        favorite.setCustomerId(rs.getLong("user_id"));
        favorite.setEventId(rs.getLong("event_id"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            favorite.setCreatedAt(created.toLocalDateTime());
        }
        return favorite;
    }
}
