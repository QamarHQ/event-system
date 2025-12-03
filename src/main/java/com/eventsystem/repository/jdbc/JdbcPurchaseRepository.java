package com.eventsystem.repository.jdbc;

import com.eventsystem.config.DatabaseConfig;
import com.eventsystem.model.Purchase;
import com.eventsystem.repository.PurchaseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of PurchaseRepository - works with actual database schema
 */
public class JdbcPurchaseRepository implements PurchaseRepository {

    private static final Logger logger = LoggerFactory.getLogger(JdbcPurchaseRepository.class);

    private static final String INSERT_PURCHASE = 
        "INSERT INTO purchases (user_id, event_id, ticket_type_id, quantity, total_price, purchase_time, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
    
    private static final String SELECT_BY_USER = 
        "SELECT p.id, p.user_id, p.event_id, p.ticket_type_id, p.quantity, p.total_price, p.purchase_time, p.status " +
        "FROM purchases p " +
        "INNER JOIN events e ON p.event_id = e.id " +
        "WHERE p.user_id = ? AND e.is_active = 1 " +
        "ORDER BY p.purchase_time DESC";
    
    private static final String SELECT_BY_EVENT = 
        "SELECT id, user_id, event_id, ticket_type_id, quantity, total_price, purchase_time, status FROM purchases WHERE event_id = ? ORDER BY purchase_time DESC";

    @Override
    public void create(Purchase purchase) {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_PURCHASE, Statement.RETURN_GENERATED_KEYS)) {
            
            statement.setLong(1, purchase.getCustomerId());
            statement.setLong(2, purchase.getEventId());
            statement.setLong(3, purchase.getTicketTypeId());
            statement.setInt(4, purchase.getQuantity());
            statement.setBigDecimal(5, purchase.getTotalAmount());
            statement.setString(6, purchase.getPurchasedAt() != null ? 
                purchase.getPurchasedAt().toString() : LocalDateTime.now().toString());
            statement.setString(7, purchase.getStatus() != null ? purchase.getStatus() : "CONFIRMED");
            
            int affectedRows = statement.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        purchase.setId(generatedKeys.getLong(1));
                    }
                }
                logger.info("Created purchase with ID: {}", purchase.getId());
            }
            
        } catch (SQLException e) {
            logger.error("Error creating purchase", e);
            throw new RuntimeException("Failed to create purchase", e);
        }
    }

    @Override
    public List<Purchase> findByUser(long userId) {
        List<Purchase> purchases = new ArrayList<>();
        
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_USER)) {
            
            statement.setLong(1, userId);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    purchases.add(mapResultSetToPurchase(resultSet));
                }
            }
            
            logger.info("Found {} purchases for user {}", purchases.size(), userId);
            
        } catch (SQLException e) {
            logger.error("Error finding purchases for user: {}", userId, e);
        }
        
        return purchases;
    }

    @Override
    public List<Purchase> findByEvent(long eventId) {
        List<Purchase> purchases = new ArrayList<>();
        
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_EVENT)) {
            
            statement.setLong(1, eventId);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    purchases.add(mapResultSetToPurchase(resultSet));
                }
            }
            
            logger.info("Found {} purchases for event {}", purchases.size(), eventId);
            
        } catch (SQLException e) {
            logger.error("Error finding purchases for event: {}", eventId, e);
        }
        
        return purchases;
    }

    @Override
    public List<Purchase> findBetween(LocalDateTime startInclusive, LocalDateTime endExclusive) {
        List<Purchase> purchases = new ArrayList<>();
        
        String sql = "SELECT id, user_id, event_id, ticket_type_id, quantity, total_price, purchase_time, status FROM purchases WHERE purchase_time >= ? AND purchase_time < ? ORDER BY purchase_time DESC";
        
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setString(1, startInclusive.toString());
            statement.setString(2, endExclusive.toString());
            
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    purchases.add(mapResultSetToPurchase(resultSet));
                }
            }
            
            logger.info("Found {} purchases between {} and {}", purchases.size(), startInclusive, endExclusive);
            
        } catch (SQLException e) {
            logger.error("Error finding purchases between dates", e);
        }
        
        return purchases;
    }

    /**
     * Map database result set to Purchase object
     */
    private Purchase mapResultSetToPurchase(ResultSet resultSet) throws SQLException {
        Purchase purchase = new Purchase();
        purchase.setId(resultSet.getLong("id"));
        purchase.setCustomerId(resultSet.getLong("user_id"));
        purchase.setEventId(resultSet.getLong("event_id"));
        purchase.setTicketTypeId(resultSet.getLong("ticket_type_id"));
        purchase.setQuantity(resultSet.getInt("quantity"));
        purchase.setTotalAmount(resultSet.getBigDecimal("total_price"));
        purchase.setStatus(resultSet.getString("status"));
        
        String purchaseTimeStr = resultSet.getString("purchase_time");
        if (purchaseTimeStr != null) {
            purchase.setPurchasedAt(LocalDateTime.parse(purchaseTimeStr));
        }
        
        // Load ticket type and event names for display
        loadTicketTypeAndEventNames(purchase, resultSet.getLong("ticket_type_id"), resultSet.getLong("event_id"));
        
        return purchase;
    }

    /**
     * Get ticket type ID by event and ticket type name
     */
    private long getTicketTypeId(long eventId, String ticketTypeName) {
        String sql = "SELECT id FROM ticket_types WHERE event_id = ? AND name = ?";
        
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setLong(1, eventId);
            statement.setString(2, ticketTypeName != null ? ticketTypeName : "General");
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getLong("id");
                }
            }
        } catch (SQLException e) {
            logger.warn("Error finding ticket type ID, using fallback: {}", e.getMessage());
        }
        
        return 1; // Fallback to first ticket type
    }

    /**
     * Load ticket type and event names for display
     */
    private void loadTicketTypeAndEventNames(Purchase purchase, long ticketTypeId, long eventId) {
        // Load ticket type name
        String ticketTypeSql = "SELECT name FROM ticket_types WHERE id = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(ticketTypeSql)) {
            
            statement.setLong(1, ticketTypeId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    purchase.setTicketTypeName(resultSet.getString("name"));
                }
            }
        } catch (SQLException e) {
            logger.warn("Error loading ticket type name: {}", e.getMessage());
            purchase.setTicketTypeName("General");
        }

        // Load event name
        String eventSql = "SELECT title FROM events WHERE id = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(eventSql)) {
            
            statement.setLong(1, eventId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    purchase.setEventName(resultSet.getString("title"));
                }
            }
        } catch (SQLException e) {
            logger.warn("Error loading event name: {}", e.getMessage());
            purchase.setEventName("Event");
        }
    }
}