package com.eventsystem.service;

import com.eventsystem.dto.EventSalesSummary;
import com.eventsystem.dto.SalesByTicketType;
import com.eventsystem.dto.TransactionRecord;

import java.sql.SQLException;
import java.util.List;

/**
 * Supplies organizer dashboards with aggregated data.
 */
public interface AnalyticsService {

    EventSalesSummary loadSalesSummary(long eventId) throws SQLException;

    List<SalesByTicketType> loadTicketTypeBreakdown(long eventId) throws SQLException;

    List<TransactionRecord> loadRecentTransactions(long eventId) throws SQLException;
}
