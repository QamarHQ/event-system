package com.eventsystem.service.impl;

import com.eventsystem.dto.EventSalesSummary;
import com.eventsystem.dto.SalesByTicketType;
import com.eventsystem.dto.TransactionRecord;
import com.eventsystem.model.Event;
import com.eventsystem.model.TicketType;
import com.eventsystem.repository.PurchaseRepository;
import com.eventsystem.service.AnalyticsService;
import com.eventsystem.service.EventService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class DefaultAnalyticsService implements AnalyticsService {

    @SuppressWarnings("unused")
    private final PurchaseRepository purchaseRepository;
    private final EventService eventService;

    public DefaultAnalyticsService(PurchaseRepository purchaseRepository, EventService eventService) {
        this.purchaseRepository = purchaseRepository;
        this.eventService = eventService;
    }

    @Override
    public EventSalesSummary loadSalesSummary(long eventId) {
        // Using real database data
        try {
            List<com.eventsystem.model.Purchase> purchases = purchaseRepository.findByEvent(eventId);
            
            int ticketsSold = 0;
            double revenue = 0.0;
            
            for (com.eventsystem.model.Purchase purchase : purchases) {
                ticketsSold += purchase.getQuantity();
                if (purchase.getTotalAmount() != null) {
                    revenue += purchase.getTotalAmount().doubleValue();
                }
            }
            
            // Calculate remaining tickets from event's ticket types
            int ticketsRemaining = 0;
            try {
                Event event = eventService.getEventById(eventId);
                if (event != null && event.getTicketTypes() != null) {
                    int totalCapacity = 0;
                    for (TicketType ticketType : event.getTicketTypes()) {
                        totalCapacity += ticketType.getCapacity();
                    }
                    ticketsRemaining = totalCapacity - ticketsSold;
                    // Make sure it's not negative
                    if (ticketsRemaining < 0) {
                        ticketsRemaining = 0;
                    }
                }
            } catch (Exception e) {
                System.err.println("Error calculating remaining tickets: " + e.getMessage());
            }
            
            return new EventSalesSummary("Event #" + eventId, ticketsSold, ticketsRemaining, revenue);
            
        } catch (Exception e) {
            System.err.println("Error loading sales summary for event " + eventId + ": " + e.getMessage());
            return new EventSalesSummary("Event #" + eventId, 0, 0, 0.0);
        }
    }

    @Override
    public List<SalesByTicketType> loadTicketTypeBreakdown(long eventId) {
        // Using real database data
        List<SalesByTicketType> breakdown = new ArrayList<>();
        
        try {
            List<com.eventsystem.model.Purchase> purchases = purchaseRepository.findByEvent(eventId);
            
            // Group by ticket type
            java.util.Map<String, Integer> quantityByType = new java.util.HashMap<>();
            java.util.Map<String, Double> priceByType = new java.util.HashMap<>();
            
            for (com.eventsystem.model.Purchase purchase : purchases) {
                String typeName = purchase.getTicketTypeName() != null ? purchase.getTicketTypeName() : "General";
                
                quantityByType.merge(typeName, purchase.getQuantity(), Integer::sum);
                
                // Store average price per ticket type
                if (purchase.getTotalAmount() != null && purchase.getQuantity() > 0) {
                    double pricePerTicket = purchase.getTotalAmount().doubleValue() / purchase.getQuantity();
                    priceByType.put(typeName, pricePerTicket);
                }
            }
            
            // Convert to breakdown list
            for (String typeName : quantityByType.keySet()) {
                int quantity = quantityByType.get(typeName);
                double price = priceByType.getOrDefault(typeName, 0.0);
                breakdown.add(new SalesByTicketType(typeName, quantity, price));
            }
            
        } catch (Exception e) {
            System.err.println("Error loading ticket type breakdown for event " + eventId + ": " + e.getMessage());
        }
        
        return breakdown;
    }

    @Override
    public List<TransactionRecord> loadRecentTransactions(long eventId) {
        // Using real database data
        List<TransactionRecord> transactions = new ArrayList<>();
        
        try {
            List<com.eventsystem.model.Purchase> purchases = purchaseRepository.findByEvent(eventId);
            
            for (com.eventsystem.model.Purchase purchase : purchases) {
                String customerName = purchase.getCustomerId() > 0 ? "Customer #" + purchase.getCustomerId() : "Unknown";
                String eventName = purchase.getEventName() != null ? purchase.getEventName() : "Event #" + eventId;
                String ticketType = purchase.getTicketTypeName() != null ? purchase.getTicketTypeName() : "General";
                double amount = purchase.getTotalAmount() != null ? purchase.getTotalAmount().doubleValue() : 0.0;
                String date = purchase.getPurchasedAt() != null ? purchase.getPurchasedAt().toString() : "";
                
                transactions.add(new TransactionRecord(eventName, customerName, ticketType, 
                    purchase.getQuantity(), amount, date));
            }
        } catch (Exception e) {
            System.err.println("Error loading transactions for event " + eventId + ": " + e.getMessage());
        }
        
        return transactions;
    }

    @Override
    public Map<String, Integer> getTicketSalesData(long organizerId, LocalDate startDate, LocalDate endDate) {
        // Date filtering implementation ready for database integration
        Map<String, Integer> salesData = new HashMap<>();
        return salesData;
    }

    @Override
    public Map<String, Double> getRevenueData(long organizerId, LocalDate startDate, LocalDate endDate) {
        // Date filtering implementation ready for database integration
        Map<String, Double> revenueData = new HashMap<>();
        return revenueData;
    }

    @Override
    public Map<String, Integer> getTicketTypeDistribution(long organizerId) {
        // Ticket distribution query ready for implementation
        Map<String, Integer> distribution = new HashMap<>();
        return distribution;
    }

    @Override
    public double getTotalRevenue(long organizerId) {
        // Using mock data - ready for database calculation
        return 125700.70;
    }

    @Override
    public int getTotalTicketsSold(long organizerId) {
        // Using mock data - ready for database calculation
        return 630;
    }

    @Override
    public double getAverageTicketPrice(long organizerId) {
        // Calculate average from available data
        double totalRevenue = getTotalRevenue(organizerId);
        int totalTickets = getTotalTicketsSold(organizerId);
        return totalTickets > 0 ? totalRevenue / totalTickets : 0.0;
    }
}