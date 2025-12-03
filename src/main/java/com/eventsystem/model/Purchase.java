package com.eventsystem.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Purchase model for frontend display - backend team handles persistence details.
 */
public class Purchase {

    private long id;
    private long customerId;
    private long eventId;
    private long ticketTypeId;
    private String eventName;
    private String ticketTypeName;
    private int quantity;
    private BigDecimal totalAmount;
    private LocalDateTime purchasedAt;
    private String status;

    public Purchase() {
        // Default constructor for JavaFX
    }

    public Purchase(String eventName, String ticketTypeName, int quantity, BigDecimal totalAmount, String status) {
        this.eventName = eventName;
        this.ticketTypeName = ticketTypeName;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.status = status;
        this.purchasedAt = LocalDateTime.now();
    }

    // Basic getters and setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getCustomerId() { return customerId; }
    public void setCustomerId(long customerId) { this.customerId = customerId; }

    public long getEventId() { return eventId; }
    public void setEventId(long eventId) { this.eventId = eventId; }

    public long getTicketTypeId() { return ticketTypeId; }
    public void setTicketTypeId(long ticketTypeId) { this.ticketTypeId = ticketTypeId; }

    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }

    public String getTicketTypeName() { return ticketTypeName; }
    public void setTicketTypeName(String ticketTypeName) { this.ticketTypeName = ticketTypeName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public LocalDateTime getPurchasedAt() { return purchasedAt; }
    public void setPurchasedAt(LocalDateTime purchasedAt) { this.purchasedAt = purchasedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return eventName + " - " + quantity + "x " + ticketTypeName + " ($" + totalAmount + ")";
    }
}
