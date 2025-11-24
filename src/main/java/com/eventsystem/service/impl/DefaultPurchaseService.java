package com.eventsystem.service.impl;

import com.eventsystem.model.Purchase;
import com.eventsystem.repository.PurchaseRepository;
import com.eventsystem.service.PurchaseService;

import java.sql.SQLException;
import java.util.List;

/**
 * Default implementation for ticket purchasing workflows.
 */
public class DefaultPurchaseService implements PurchaseService {

    private final PurchaseRepository purchaseRepository;

    public DefaultPurchaseService(PurchaseRepository purchaseRepository) {
        this.purchaseRepository = purchaseRepository;
    }

    @Override
    public Purchase purchaseTickets(Purchase purchase) throws SQLException {
        purchaseRepository.create(purchase);
        return purchase;
    }

    @Override
    public List<Purchase> getPurchaseHistoryForCustomer(long customerId) throws SQLException {
        return purchaseRepository.findByCustomer(customerId);
    }

    @Override
    public List<Purchase> getPurchasesForEvent(long eventId) throws SQLException {
        return purchaseRepository.findByEvent(eventId);
    }
}
