package com.eventsystem.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Purchase record persisted by repositories and displayed in the UI.
 */
public class Purchase {

    private long id;
    private long userId;
    private long eventId;
    private int quantityGeneral;
    private int quantityVip;
    private BigDecimal totalAmount;
    private LocalDateTime purchasedAt;

    public Purchase() {
        this.purchasedAt = LocalDateTime.now();
    }

    public Purchase(long userId,
                    long eventId,
                    int quantityGeneral,
                    int quantityVip,
                    BigDecimal totalAmount) {
        this.userId = userId;
        this.eventId = eventId;
        this.quantityGeneral = quantityGeneral;
        this.quantityVip = quantityVip;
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

    public int getQuantityGeneral() {
        return quantityGeneral;
    }

    public void setQuantityGeneral(int quantityGeneral) {
        this.quantityGeneral = quantityGeneral;
    }

    public int getQuantityVip() {
        return quantityVip;
    }

    public void setQuantityVip(int quantityVip) {
        this.quantityVip = quantityVip;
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
