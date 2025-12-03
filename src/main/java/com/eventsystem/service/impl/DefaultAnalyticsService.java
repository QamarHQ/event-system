package com.eventsystem.service.impl;

import com.eventsystem.dto.EventSalesSummary;
import com.eventsystem.dto.SalesByTicketType;
import com.eventsystem.dto.TransactionRecord;
import com.eventsystem.model.Purchase;
import com.eventsystem.repository.PurchaseRepository;
import com.eventsystem.service.AnalyticsService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Default implementation of AnalyticsService.
 */
public class DefaultAnalyticsService implements AnalyticsService {

    private final PurchaseRepository purchaseRepository;

    public DefaultAnalyticsService(PurchaseRepository purchaseRepository) {
        this.purchaseRepository = purchaseRepository;
    }

    @Override
    public Map<String, Integer> getTicketSalesData(long organizerId, LocalDate startDate, LocalDate endDate) {
        // This would require filtering by date range
        // For now, return empty map as date filtering needs more complex queries
        Map<String, Integer> salesData = new HashMap<>();
        
        // TODO: Implement date-range filtering in repository
        // For now, just return total tickets sold by organizer
        
        return salesData;
    }

    @Override
    public Map<String, Double> getRevenueData(long organizerId, LocalDate startDate, LocalDate endDate) {
        // This would require filtering by date range
        // For now, return empty map as date filtering needs more complex queries
        Map<String, Double> revenueData = new HashMap<>();
        
        // TODO: Implement date-range filtering in repository
        
        return revenueData;
    }

    @Override
    public Map<String, Integer> getTicketTypeDistribution(long organizerId) {
        // This would require grouping purchases by ticket type
        // For now, return empty map
        Map<String, Integer> distribution = new HashMap<>();
        
        // TODO: Implement ticket type distribution query in repository
        
        return distribution;
    }

    @Override
    public double getTotalRevenue(long organizerId) {
        return 0.0;
    }

    @Override
    public int getTotalTicketsSold(long organizerId) {
        return 0;
    }

    @Override
    public double getAverageTicketPrice(long organizerId) {
        return 0.0;
    }

    /*
     * Per-event adapters used by UI controllers. These override the default no-op
     * implementations on the AnalyticsService interface and provide simple
     * aggregations based on PurchaseRepository.findByEvent(eventId).
     */
    @Override
    public EventSalesSummary loadSalesSummary(long eventId) {
        List<Purchase> purchases = purchaseRepository.findByEvent(eventId);

        int ticketsSold = purchases.stream()
                .mapToInt(p -> p.getQuantityGeneral() + p.getQuantityVip())
                .sum();

        BigDecimal revenue = purchases.stream()
                .map(Purchase::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Remaining capacity and event name are not available from purchases alone.
        // Use placeholders for now.
        int remainingCapacity = 0; // TODO: fetch from EventRepository if needed
        String eventName = "Event #" + eventId;

        return new EventSalesSummary(eventName, ticketsSold, remainingCapacity, revenue.doubleValue());
    }

    @Override
    public List<SalesByTicketType> loadTicketTypeBreakdown(long eventId) {
        List<Purchase> purchases = purchaseRepository.findByEvent(eventId);
        int general = purchases.stream().mapToInt(Purchase::getQuantityGeneral).sum();
        int vip = purchases.stream().mapToInt(Purchase::getQuantityVip).sum();

        List<SalesByTicketType> breakdown = new ArrayList<>();
        breakdown.add(new SalesByTicketType("General Admission", general, 0.0));
        breakdown.add(new SalesByTicketType("VIP", vip, 0.0));
        return breakdown;
    }

    @Override
    public List<TransactionRecord> loadRecentTransactions(long eventId) {
        List<Purchase> purchases = purchaseRepository.findByEvent(eventId);
        List<TransactionRecord> records = new ArrayList<>();
        for (Purchase p : purchases) {
            String ticketType;
            int qty = 0;
            if (p.getQuantityGeneral() > 0 && p.getQuantityVip() > 0) {
                ticketType = "General+VIP";
                qty = p.getQuantityGeneral() + p.getQuantityVip();
            } else if (p.getQuantityVip() > 0) {
                ticketType = "VIP";
                qty = p.getQuantityVip();
            } else {
                ticketType = "General";
                qty = p.getQuantityGeneral();
            }

            String customer = "User #" + p.getUserId();
            String eventName = "Event #" + p.getEventId();
            double amount = p.getTotalAmount() != null ? p.getTotalAmount().doubleValue() : 0.0;
            String date = p.getPurchasedAt() != null ? p.getPurchasedAt().toString() : "";

            records.add(new TransactionRecord(eventName, customer, ticketType, qty, amount, date));
        }
        return records;
    }
}
