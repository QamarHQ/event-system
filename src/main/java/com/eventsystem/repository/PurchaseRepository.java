package com.eventsystem.repository;

import com.eventsystem.model.Purchase;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Purchase persistence.
 */
public interface PurchaseRepository {

    // Purchase CRUD operations
    void create(Purchase purchase);
    List<Purchase> findByUser(long userId);
    List<Purchase> findByEvent(long eventId);
    List<Purchase> findBetween(LocalDateTime startInclusive, LocalDateTime endExclusive);
}
