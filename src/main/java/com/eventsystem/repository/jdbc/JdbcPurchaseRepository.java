package com.eventsystem.repository.jdbc;

import com.eventsystem.model.Purchase;
import com.eventsystem.repository.BaseRepository;
import com.eventsystem.repository.PurchaseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation for purchase persistence.
 */
public class JdbcPurchaseRepository extends BaseRepository implements PurchaseRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(JdbcPurchaseRepository.class);

    private static final String INSERT_SQL = "INSERT INTO purchases(customer_id, event_id, ticket_type_id, quantity, total_amount, purchased_at) VALUES(?,?,?,?,?,?)";
    private static final String SELECT_BY_CUSTOMER_SQL = "SELECT * FROM purchases WHERE customer_id = ? ORDER BY purchased_at DESC";
    private static final String SELECT_BY_EVENT_SQL = "SELECT * FROM purchases WHERE event_id = ? ORDER BY purchased_at DESC";
    private static final String SELECT_BETWEEN_SQL = "SELECT * FROM purchases WHERE purchased_at BETWEEN ? AND ? ORDER BY purchased_at DESC";

    @Override
    public void create(Purchase purchase) throws SQLException {
        LOGGER.debug("Recording purchase for event {}", purchase.getEventId());
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
            statement.setLong(1, purchase.getCustomerId());
            statement.setLong(2, purchase.getEventId());
            statement.setLong(3, purchase.getTicketTypeId());
            statement.setInt(4, purchase.getQuantity());
            statement.setBigDecimal(5, purchase.getTotalAmount());
            statement.setObject(6, purchase.getPurchasedAt());
            statement.executeUpdate();
        }
    }

    @Override
    public List<Purchase> findByCustomer(long customerId) throws SQLException {
        return executeListQuery(SELECT_BY_CUSTOMER_SQL, customerId);
    }

    @Override
    public List<Purchase> findByEvent(long eventId) throws SQLException {
        return executeListQuery(SELECT_BY_EVENT_SQL, eventId);
    }

    @Override
    public List<Purchase> findBetween(LocalDateTime startInclusive, LocalDateTime endExclusive) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BETWEEN_SQL)) {
            statement.setObject(1, startInclusive);
            statement.setObject(2, endExclusive);
            try (ResultSet rs = statement.executeQuery()) {
                List<Purchase> purchases = new ArrayList<>();
                while (rs.next()) {
                    purchases.add(mapRow(rs));
                }
                return purchases;
            }
        }
    }

    private List<Purchase> executeListQuery(String sql, long id) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                List<Purchase> purchases = new ArrayList<>();
                while (rs.next()) {
                    purchases.add(mapRow(rs));
                }
                return purchases;
            }
        }
    }

    private Purchase mapRow(ResultSet rs) throws SQLException {
        Purchase purchase = new Purchase();
        purchase.setId(rs.getLong("id"));
        purchase.setCustomerId(rs.getLong("customer_id"));
        purchase.setEventId(rs.getLong("event_id"));
        purchase.setTicketTypeId(rs.getLong("ticket_type_id"));
        purchase.setQuantity(rs.getInt("quantity"));
        purchase.setTotalAmount(rs.getBigDecimal("total_amount"));
        purchase.setPurchasedAt(rs.getObject("purchased_at", LocalDateTime.class));
        return purchase;
    }
}
