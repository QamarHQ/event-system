package com.eventsystem.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a purchase line for the transaction log TableView.
 */
public record TransactionRecord(long purchaseId,
                                 String customerName,
                                 BigDecimal totalAmount,
                                 LocalDateTime purchasedAt) {
}
