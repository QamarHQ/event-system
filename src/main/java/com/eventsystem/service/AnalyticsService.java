package com.eventsystem.service;

import java.util.Map;
import java.time.LocalDate;

/**
 * Service interface for analytics data - implemented by backend team.
 * Frontend controllers call these methods for charts and reports.
 * 
 * ANALYTICS TEAM (LEDIAN) RESPONSIBILITIES:
 * - DefaultAnalyticsService provides mock data for testing
 * - PieChart data: Tickets sold vs remaining capacity
 * - BarChart data: Sales by ticket type for each event
 * - Revenue statistics and growth metrics
 * - Transaction logs with proper sorting/filtering
 * - Date range filtering for all analytics
 * - Query optimization for dashboard performance
 * 
 * FRONTEND INTEGRATION (ALREADY DONE ✅):
 * - OrganizerMainController calls these methods
 * - Data is bound to PieChart, BarChart, and TableView
 * - Real-time refresh when date filters change
 */
public interface AnalyticsService {

    // Sales analytics for charts
    Map<String, Integer> getTicketSalesData(long organizerId, LocalDate startDate, LocalDate endDate);
    Map<String, Double> getRevenueData(long organizerId, LocalDate startDate, LocalDate endDate);
    Map<String, Integer> getTicketTypeDistribution(long organizerId);
    
    // Summary statistics
    double getTotalRevenue(long organizerId);
    int getTotalTicketsSold(long organizerId);
    double getAverageTicketPrice(long organizerId);
    
    // Adapter methods for controllers (placeholder implementations)
    default com.eventsystem.dto.EventSalesSummary loadSalesSummary(long eventId) {
        return new com.eventsystem.dto.EventSalesSummary("Event", 0, 0, 0.0);
    }
    
    default java.util.List<com.eventsystem.dto.SalesByTicketType> loadTicketTypeBreakdown(long eventId) {
        return new java.util.ArrayList<>();
    }
    
    default java.util.List<com.eventsystem.dto.TransactionRecord> loadRecentTransactions(long eventId) {
        return new java.util.ArrayList<>();
    }
}
