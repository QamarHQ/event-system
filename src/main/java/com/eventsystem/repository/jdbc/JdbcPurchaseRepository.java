package com.eventsystem.repository.jdbc;

import com.eventsystem.model.Purchase;
import com.eventsystem.repository.BaseRepository;
import com.eventsystem.repository.PurchaseRepository;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of PurchaseRepository using SQLite.
 */
public class JdbcPurchaseRepository extends BaseRepository implements PurchaseRepository {

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Override
    public void create(Purchase purchase) {
        String sql = "INSERT INTO purchases (user_id, event_id, ticket_type_id, quantity, total_price, " +
                     "purchase_time, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, purchase.getCustomerId());
            stmt.setLong(2, purchase.getEventId());
            
            // Get ticket_type_id from ticket type name
            long ticketTypeId = getTicketTypeIdByName(purchase.getEventId(), purchase.getTicketTypeName());
            stmt.setLong(3, ticketTypeId);
            
            stmt.setInt(4, purchase.getQuantity());
            stmt.setBigDecimal(5, purchase.getTotalAmount());
            
            LocalDateTime purchaseTime = purchase.getPurchasedAt() != null ? 
                purchase.getPurchasedAt() : LocalDateTime.now();
            stmt.setString(6, purchaseTime.format(ISO_FORMATTER));
            
            stmt.setString(7, purchase.getStatus() != null ? purchase.getStatus() : "CONFIRMED");
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    purchase.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create purchase", e);
        }
    }

    @Override
    public List<Purchase> findByCustomer(long customerId) {
        String sql = "SELECT p.id, p.user_id, p.event_id, p.ticket_type_id, p.quantity, p.total_price, " +
                     "p.purchase_time, p.status, e.title AS event_name, tt.name AS ticket_type_name " +
                     "FROM purchases p " +
                     "JOIN events e ON p.event_id = e.id " +
                     "JOIN ticket_types tt ON p.ticket_type_id = tt.id " +
                     "WHERE p.user_id = ? " +
                     "ORDER BY p.purchase_time DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, customerId);
            return findPurchasesByPreparedStatement(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find purchases by customer: " + customerId, e);
        }
    }

    @Override
    public List<Purchase> findByEvent(long eventId) {
        String sql = "SELECT p.id, p.user_id, p.event_id, p.ticket_type_id, p.quantity, p.total_price, " +
                     "p.purchase_time, p.status, e.title AS event_name, tt.name AS ticket_type_name " +
                     "FROM purchases p " +
                     "JOIN events e ON p.event_id = e.id " +
                     "JOIN ticket_types tt ON p.ticket_type_id = tt.id " +
                     "WHERE p.event_id = ? " +
                     "ORDER BY p.purchase_time DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, eventId);
            return findPurchasesByPreparedStatement(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find purchases by event: " + eventId, e);
        }
    }

    @Override
    public List<Purchase> findBetween(LocalDateTime startInclusive, LocalDateTime endExclusive) {
        String sql = "SELECT p.id, p.user_id, p.event_id, p.ticket_type_id, p.quantity, p.total_price, " +
                     "p.purchase_time, p.status, e.title AS event_name, tt.name AS ticket_type_name " +
                     "FROM purchases p " +
                     "JOIN events e ON p.event_id = e.id " +
                     "JOIN ticket_types tt ON p.ticket_type_id = tt.id " +
                     "WHERE p.purchase_time >= ? AND p.purchase_time < ? " +
                     "ORDER BY p.purchase_time DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, startInclusive.format(ISO_FORMATTER));
            stmt.setString(2, endExclusive.format(ISO_FORMATTER));
            return findPurchasesByPreparedStatement(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find purchases between dates", e);
        }
    }

    /**
     * Find purchases by organizer (for analytics).
     */
    public List<Purchase> findByOrganizer(long organizerId) {
        String sql = "SELECT p.id, p.user_id, p.event_id, p.ticket_type_id, p.quantity, p.total_price, " +
                     "p.purchase_time, p.status, e.title AS event_name, tt.name AS ticket_type_name " +
                     "FROM purchases p " +
                     "JOIN events e ON p.event_id = e.id " +
                     "JOIN ticket_types tt ON p.ticket_type_id = tt.id " +
                     "WHERE e.organizer_id = ? " +
                     "ORDER BY p.purchase_time DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, organizerId);
            return findPurchasesByPreparedStatement(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find purchases by organizer: " + organizerId, e);
        }
    }

    /**
     * Get total tickets sold for an event.
     */
    public int getTotalTicketsSold(long eventId) {
        String sql = "SELECT COALESCE(SUM(quantity), 0) AS total FROM purchases WHERE event_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, eventId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get total tickets sold for event: " + eventId, e);
        }
        
        return 0;
    }

    /**
     * Get total tickets sold by ticket type for an event.
     */
    public int getTotalTicketsSoldByType(long eventId, long ticketTypeId) {
        String sql = "SELECT COALESCE(SUM(quantity), 0) AS total FROM purchases " +
                     "WHERE event_id = ? AND ticket_type_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, eventId);
            stmt.setLong(2, ticketTypeId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get tickets sold by type", e);
        }
        
        return 0;
    }

    /**
     * Get total revenue for an event.
     */
    public BigDecimal getTotalRevenue(long eventId) {
        String sql = "SELECT COALESCE(SUM(total_price), 0) AS revenue FROM purchases WHERE event_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, eventId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("revenue");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get total revenue for event: " + eventId, e);
        }
        
        return BigDecimal.ZERO;
    }

    /**
     * Get total revenue for an organizer.
     */
    public BigDecimal getTotalRevenueForOrganizer(long organizerId) {
        String sql = "SELECT COALESCE(SUM(p.total_price), 0) AS revenue " +
                     "FROM purchases p " +
                     "JOIN events e ON p.event_id = e.id " +
                     "WHERE e.organizer_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, organizerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("revenue");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get total revenue for organizer: " + organizerId, e);
        }
        
        return BigDecimal.ZERO;
    }

    /**
     * Helper method to get ticket type ID by name and event.
     */
    private long getTicketTypeIdByName(long eventId, String ticketTypeName) throws SQLException {
        String sql = "SELECT id FROM ticket_types WHERE event_id = ? AND name = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, eventId);
            stmt.setString(2, ticketTypeName);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("id");
                } else {
                    throw new SQLException("Ticket type not found: " + ticketTypeName);
                }
            }
        }
    }

    /**
     * Helper method to execute a prepared statement and return list of purchases.
     */
    private List<Purchase> findPurchasesByPreparedStatement(PreparedStatement stmt) throws SQLException {
        List<Purchase> purchases = new ArrayList<>();
        
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                purchases.add(mapRowToPurchase(rs));
            }
        }
        
        return purchases;
    }

    /**
     * Map a result set row to a Purchase object.
     */
    private Purchase mapRowToPurchase(ResultSet rs) throws SQLException {
        Purchase purchase = new Purchase();
        purchase.setId(rs.getLong("id"));
        purchase.setCustomerId(rs.getLong("user_id"));
        purchase.setEventId(rs.getLong("event_id"));
        purchase.setEventName(rs.getString("event_name"));
        purchase.setTicketTypeName(rs.getString("ticket_type_name"));
        purchase.setQuantity(rs.getInt("quantity"));
        purchase.setTotalAmount(rs.getBigDecimal("total_price"));
        purchase.setStatus(rs.getString("status"));
        
        // Parse purchase_time from ISO format
        String purchaseTimeStr = rs.getString("purchase_time");
        if (purchaseTimeStr != null) {
            purchase.setPurchasedAt(LocalDateTime.parse(purchaseTimeStr, ISO_FORMATTER));
        }
        
        return purchase;
    }
}
