package com.eventsystem.service.impl;

import com.eventsystem.repository.PurchaseRepository;
import com.eventsystem.repository.jdbc.JdbcPurchaseRepository;
import com.eventsystem.service.AnalyticsService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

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
        if (organizerId <= 0) {
            return 0.0;
        }

        if (purchaseRepository instanceof JdbcPurchaseRepository) {
            BigDecimal revenue = ((JdbcPurchaseRepository) purchaseRepository)
                .getTotalRevenueForOrganizer(organizerId);
            return revenue.doubleValue();
        }

        return 0.0;
    }

    @Override
    public int getTotalTicketsSold(long organizerId) {
        if (organizerId <= 0) {
            return 0;
        }

        if (purchaseRepository instanceof JdbcPurchaseRepository) {
            // Get all purchases for organizer and sum quantities
            var purchases = ((JdbcPurchaseRepository) purchaseRepository).findByOrganizer(organizerId);
            return purchases.stream().mapToInt(p -> p.getQuantity()).sum();
        }

        return 0;
    }

    @Override
    public double getAverageTicketPrice(long organizerId) {
        if (organizerId <= 0) {
            return 0.0;
        }

        double totalRevenue = getTotalRevenue(organizerId);
        int totalTickets = getTotalTicketsSold(organizerId);

        if (totalTickets == 0) {
            return 0.0;
        }

        return BigDecimal.valueOf(totalRevenue)
            .divide(BigDecimal.valueOf(totalTickets), 2, RoundingMode.HALF_UP)
            .doubleValue();
    }
}
