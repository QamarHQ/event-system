package com.eventsystem.dto;

import java.math.BigDecimal;

/**
 * Aggregated organizer dashboard metrics.
 */
public record EventSalesSummary(long eventId,
                                int ticketsSold,
                                int ticketsRemaining,
                                BigDecimal revenueTotal,
                                double sellThroughPercentage) {
}
