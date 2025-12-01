package com.eventsystem.repository;

import com.eventsystem.model.Purchase;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Purchase persistence - implemented by database team.
 * 
 * DATABASE TEAM RESPONSIBILITIES:
 * - TODO: Create PurchaseRepositoryImpl class with JDBC implementation
 * - TODO: Design Purchases table schema (id, customer_id, event_id, ticket_type_id, quantity, total_amount, purchase_date, status)
 * - TODO: Add foreign key constraints (customer_id -> users.id, event_id -> events.id, ticket_type_id -> ticket_types.id)
 * - TODO: Implement transaction handling for purchase operations
 * - TODO: Add inventory checking (prevent overselling tickets)
 * - TODO: Create indexes for analytics queries (customer_id, event_id, purchase_date)
 * - TODO: Implement purchase status tracking (pending, confirmed, cancelled)
 * - TODO: Add purchase history with proper date sorting
 */
public interface PurchaseRepository {

    // Purchase CRUD operations
    void create(Purchase purchase);
    List<Purchase> findByCustomer(long customerId);
    List<Purchase> findByEvent(long eventId);
    List<Purchase> findBetween(LocalDateTime startInclusive, LocalDateTime endExclusive);
}
