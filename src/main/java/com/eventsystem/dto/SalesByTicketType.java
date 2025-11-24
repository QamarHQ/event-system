package com.eventsystem.dto;

import java.math.BigDecimal;

/**
 * Used to populate organiser bar charts by ticket type.
 */
public record SalesByTicketType(String ticketTypeName,
                                int ticketsSold,
                                BigDecimal revenue) {
}
