package com.eventsystem.repository.jdbc;

import com.eventsystem.model.Purchase;
import com.eventsystem.repository.BaseRepository;
import com.eventsystem.repository.PurchaseRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Minimal JDBC-backed purchase repository aligned with the simplified model (works with SQLite).
 */
public class JdbcPurchaseRepository extends BaseRepository implements PurchaseRepository {

    @Override
    public void create(Purchase purchase) {
        String sql = """
                INSERT INTO purchases (user_id, event_id, quantity_general, quantity_vip, total_amount, purchased_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, purchase.getUserId());
            stmt.setLong(2, purchase.getEventId());
            stmt.setInt(3, purchase.getQuantityGeneral());
            stmt.setInt(4, purchase.getQuantityVip());
            stmt.setBigDecimal(5, purchase.getTotalAmount());
            stmt.setTimestamp(6, Timestamp.valueOf(
                    purchase.getPurchasedAt() != null ? purchase.getPurchasedAt() : LocalDateTime.now()));

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        purchase.setId(rs.getLong(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create purchase", e);
        }
    }

    @Override
    public List<Purchase> findByUser(long userId) {
        String sql = """
                SELECT id, user_id, event_id, quantity_general, quantity_vip, total_amount, purchased_at
                FROM purchases
                WHERE user_id = ?
                ORDER BY purchased_at DESC
                """;
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            return mapResults(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load purchases for user " + userId, e);
        }
    }

    @Override
    public List<Purchase> findByEvent(long eventId) {
        String sql = """
                SELECT id, user_id, event_id, quantity_general, quantity_vip, total_amount, purchased_at
                FROM purchases
                WHERE event_id = ?
                ORDER BY purchased_at DESC
                """;
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, eventId);
            return mapResults(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load purchases for event " + eventId, e);
        }
    }

    @Override
    public List<Purchase> findBetween(LocalDateTime startInclusive, LocalDateTime endExclusive) {
        String sql = """
                SELECT id, user_id, event_id, quantity_general, quantity_vip, total_amount, purchased_at
                FROM purchases
                WHERE purchased_at >= ? AND purchased_at < ?
                ORDER BY purchased_at DESC
                """;
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(startInclusive));
            stmt.setTimestamp(2, Timestamp.valueOf(endExclusive));
            return mapResults(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load purchases in range", e);
        }
    }

    private List<Purchase> mapResults(PreparedStatement stmt) throws SQLException {
        List<Purchase> purchases = new ArrayList<>();
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                purchases.add(mapRow(rs));
            }
        }
        return purchases;
    }

    private Purchase mapRow(ResultSet rs) throws SQLException {
        Purchase purchase = new Purchase();
        purchase.setId(rs.getLong("id"));
        purchase.setUserId(rs.getLong("user_id"));
        purchase.setEventId(rs.getLong("event_id"));
        purchase.setQuantityGeneral(rs.getInt("quantity_general"));
        purchase.setQuantityVip(rs.getInt("quantity_vip"));
        purchase.setTotalAmount(rs.getBigDecimal("total_amount"));
        Timestamp ts = rs.getTimestamp("purchased_at");
        if (ts != null) {
            purchase.setPurchasedAt(ts.toLocalDateTime());
        }
        return purchase;
    }
}
