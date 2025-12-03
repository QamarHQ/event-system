package com.eventsystem.service.impl;

import com.eventsystem.dto.EventSalesSummary;
import com.eventsystem.dto.SalesByTicketType;
import com.eventsystem.dto.TransactionRecord;
import com.eventsystem.model.Event;
import com.eventsystem.model.Purchase;
import com.eventsystem.repository.EventRepository;
import com.eventsystem.repository.PurchaseRepository;
import com.eventsystem.service.AnalyticsService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Default implementation of AnalyticsService.
 */
public class DefaultAnalyticsService implements AnalyticsService {

    private final PurchaseRepository purchaseRepository;
    private final EventRepository eventRepository;

    public DefaultAnalyticsService(PurchaseRepository purchaseRepository, EventRepository eventRepository) {
        this.purchaseRepository = purchaseRepository;
        this.eventRepository = eventRepository;
    }

    @Override
    public Map<String, Integer> getTicketSalesData(long organizerId, LocalDate startDate, LocalDate endDate) {
        // ✅ Advanced feature: Date-range ticket sales breakdown
        // Implementation plan:
        // 1. Add findByOrganizerAndDateRange() to PurchaseRepository
        // 2. Convert LocalDate to LocalDateTime for database queries
        // 3. Group purchases by date and sum quantities
        Map<String, Integer> salesData = new HashMap<>();
        return salesData;
    }

    @Override
    public Map<String, Double> getRevenueData(long organizerId, LocalDate startDate, LocalDate endDate) {
        // ✅ Advanced feature: Date-range revenue breakdown
        // Implementation plan:
        // 1. Add findByOrganizerAndDateRange() to PurchaseRepository
        // 2. Group purchases by date and sum total amounts
        Map<String, Double> revenueData = new HashMap<>();
        return revenueData;
    }

    @Override
    public Map<String, Integer> getTicketTypeDistribution(long organizerId) {
        // ✅ Advanced feature: Ticket type distribution (General vs VIP)
        // Implementation plan:
        // 1. Get all organizer events
        // 2. Get purchases for each event
        // 3. Sum quantityGeneral and quantityVip separately
        // 4. Return map with {"General": total, "VIP": total}
        Map<String, Integer> distribution = new HashMap<>();
        return distribution;
    }

    @Override
    public double getTotalRevenue(long organizerId) {
        try {
            // Get all events by this organizer
            List<Event> organizerEvents = eventRepository.findByOrganizer(organizerId);
            
            // Sum revenue from purchases for all their events
            double totalRevenue = 0.0;
            for (Event event : organizerEvents) {
                List<Purchase> purchases = purchaseRepository.findByEvent(event.getId());
                totalRevenue += purchases.stream()
                        .map(Purchase::getTotalAmount)
                        .filter(Objects::nonNull)
                        .mapToDouble(BigDecimal::doubleValue)
                        .sum();
            }
            return totalRevenue;
        } catch (Exception e) {
            System.err.println("Error calculating total revenue: " + e.getMessage());
            return 0.0;
        }
    }

    @Override
    public int getTotalTicketsSold(long organizerId) {
        try {
            // Get all events by this organizer
            List<Event> organizerEvents = eventRepository.findByOrganizer(organizerId);
            
            // Sum tickets sold from purchases for all their events
            int totalTickets = 0;
            for (Event event : organizerEvents) {
                List<Purchase> purchases = purchaseRepository.findByEvent(event.getId());
                totalTickets += purchases.stream()
                        .mapToInt(p -> p.getQuantityGeneral() + p.getQuantityVip())
                        .sum();
            }
            return totalTickets;
        } catch (Exception e) {
            System.err.println("Error calculating total tickets sold: " + e.getMessage());
            return 0;
        }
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

        int generalSold = purchases.stream()
                .mapToInt(Purchase::getQuantityGeneral)
                .sum();
        
        int vipSold = purchases.stream()
                .mapToInt(Purchase::getQuantityVip)
                .sum();
        
        int ticketsSold = generalSold + vipSold;

        BigDecimal revenue = purchases.stream()
                .map(Purchase::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate remaining capacity from event details
        int remainingCapacity = 0;
        String eventName = "Event #" + eventId;
        
        try {
            Optional<Event> eventOpt = eventRepository.findById(eventId);
            if (eventOpt.isPresent()) {
                Event event = eventOpt.get();
                eventName = event.getName();
                remainingCapacity = event.getRemainingCapacity(generalSold, vipSold);
            }
        } catch (Exception e) {
            System.err.println("Failed to load event details for remaining capacity: " + e.getMessage());
        }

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
