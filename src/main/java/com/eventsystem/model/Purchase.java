package com.eventsystem.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Purchase record persisted by repositories and displayed in the UI.
 * Updated to support flexible ticket types instead of hardcoded VIP/General.
 */
public class Purchase {

    private long id;
    private long userId;
    private long eventId;
    private long ticketTypeId;
    private int quantity;
    private BigDecimal totalAmount;
    private LocalDateTime purchasedAt;
    private String status = "CONFIRMED";

    public Purchase() {
        this.purchasedAt = LocalDateTime.now();
    }

    public Purchase(long userId,
                    long eventId,
                    long ticketTypeId,
                    int quantity,
                    BigDecimal totalAmount) {
        this.userId = userId;
        this.eventId = eventId;
        this.ticketTypeId = ticketTypeId;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.purchasedAt = LocalDateTime.now();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getEventId() {
        return eventId;
    }

    public void setEventId(long eventId) {
        this.eventId = eventId;
    }

    public long getTicketTypeId() {
        return ticketTypeId;
    }

    public void setTicketTypeId(long ticketTypeId) {
        this.ticketTypeId = ticketTypeId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getPurchasedAt() {
        return purchasedAt;
    }

    public void setPurchasedAt(LocalDateTime purchasedAt) {
        this.purchasedAt = purchasedAt;
    }

    @Override
    public String toString() {
        return "Purchase #" + id + " - event " + eventId + " (" + purchasedAt + ")";
    }
}
