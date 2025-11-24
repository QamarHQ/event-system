package com.eventsystem.repository;

import com.eventsystem.model.Purchase;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Records and queries purchase activity.
 */
public interface PurchaseRepository {

    void create(Purchase purchase) throws SQLException;

    List<Purchase> findByCustomer(long customerId) throws SQLException;

    List<Purchase> findByEvent(long eventId) throws SQLException;

    List<Purchase> findBetween(LocalDateTime startInclusive, LocalDateTime endExclusive) throws SQLException;
}
