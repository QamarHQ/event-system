package com.eventsystem.service;

import com.eventsystem.dto.EventSalesSummary;
import com.eventsystem.dto.SalesByTicketType;
import com.eventsystem.dto.TransactionRecord;

import java.util.Map;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Service interface for analytics data supporting organizer dashboard.
 * Provides comprehensive sales analytics, revenue metrics, and transaction data.
 * Also maintains backward compatibility with existing frontend controllers.
 */
public interface AnalyticsService {

    // Event-specific analytics for dashboard
    EventSalesSummary getEventSalesSummary(long eventId);
    List<SalesByTicketType> getTicketTypeBreakdown(long eventId);
    List<TransactionRecord> getEventTransactions(long eventId);
    List<TransactionRecord> getEventTransactions(long eventId, LocalDate startDate, LocalDate endDate);
    
    // Organizer-wide analytics
    List<EventSalesSummary> getAllEventsSummary(long organizerId);
    double getTotalRevenue(long organizerId);
    int getTotalTicketsSold(long organizerId);
    double getAverageTicketPrice(long organizerId);
    
    // Sales analytics for charts
    Map<String, Integer> getTicketSalesData(long organizerId, LocalDate startDate, LocalDate endDate);
    Map<String, Double> getRevenueData(long organizerId, LocalDate startDate, LocalDate endDate);
    Map<String, Integer> getTicketTypeDistribution(long organizerId);
    
    // Revenue and growth analytics
    double getRevenueGrowth(long organizerId, LocalDate startDate, LocalDate endDate);
    Map<String, Double> getRevenueByMonth(long organizerId, int year);
    
    // Transaction analytics with filtering
    List<TransactionRecord> getTransactionsByOrganizer(long organizerId);
    List<TransactionRecord> getTransactionsByOrganizer(long organizerId, LocalDate startDate, LocalDate endDate);
    List<TransactionRecord> searchTransactions(long organizerId, String searchTerm);
    
    // Dashboard summary metrics
    int getTotalEventsCount(long organizerId);
    int getActiveEventsCount(long organizerId);
    double getAverageRevenuePerEvent(long organizerId);
    
    // Adapter methods for backwards compatibility
    default EventSalesSummary loadSalesSummary(long eventId) {
        return getEventSalesSummary(eventId);
    }
    
    default List<SalesByTicketType> loadTicketTypeBreakdown(long eventId) {
        return getTicketTypeBreakdown(eventId);
    }
    
    default List<TransactionRecord> loadRecentTransactions(long eventId) {
        return getEventTransactions(eventId);
    }
}
