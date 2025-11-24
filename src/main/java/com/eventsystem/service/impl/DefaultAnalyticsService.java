package com.eventsystem.service.impl;

import com.eventsystem.dto.EventSalesSummary;
import com.eventsystem.dto.SalesByTicketType;
import com.eventsystem.dto.TransactionRecord;
import com.eventsystem.repository.PurchaseRepository;
import com.eventsystem.service.AnalyticsService;

import java.sql.SQLException;
import java.util.List;

/**
 * Aggregates analytics data from repository layer.
 */
public class DefaultAnalyticsService implements AnalyticsService {

    private final PurchaseRepository purchaseRepository;

    public DefaultAnalyticsService(PurchaseRepository purchaseRepository) {
        this.purchaseRepository = purchaseRepository;
    }

    @Override
    public EventSalesSummary loadSalesSummary(long eventId) throws SQLException {
        var purchases = purchaseRepository.findByEvent(eventId);
        // TODO: compute values based on purchases and ticket metadata
        return new EventSalesSummary(eventId, purchases.size(), 0, null, 0.0);
    }

    @Override
    public List<SalesByTicketType> loadTicketTypeBreakdown(long eventId) throws SQLException {
        purchaseRepository.findByEvent(eventId);
        // TODO: map purchases into bar chart friendly DTOs
        return List.of();
    }

    @Override
    public List<TransactionRecord> loadRecentTransactions(long eventId) throws SQLException {
        purchaseRepository.findByEvent(eventId);
        // TODO: map purchases to transaction records once schema is finalized
        return List.of();
    }
}
