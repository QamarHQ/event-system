package com.example.eventinventory.Model;
import java.time.LocalDateTime;

public class Purchase {

    private Long id;
    private Long userId;
    private Long eventId;
    private int quantityGeneral;
    private int quantityVip;
    private double totalAmount;
    private LocalDateTime purchasedAt;

    public Purchase() {
    }

    public Purchase(Long id,
                    Long userId,
                    Long eventId,
                    int quantityGeneral,
                    int quantityVip,
                    double totalAmount,
                    LocalDateTime purchasedAt) {
        this.id = id;
        this.userId = userId;
        this.eventId = eventId;
        this.quantityGeneral = quantityGeneral;
        this.quantityVip = quantityVip;
        this.totalAmount = totalAmount;
        this.purchasedAt = purchasedAt;
    }

    // Getters and setters...

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }

    public int getQuantityGeneral() { return quantityGeneral; }
    public void setQuantityGeneral(int quantityGeneral) { this.quantityGeneral = quantityGeneral; }

    public int getQuantityVip() { return quantityVip; }
    public void setQuantityVip(int quantityVip) { this.quantityVip = quantityVip; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public LocalDateTime getPurchasedAt() { return purchasedAt; }
    public void setPurchasedAt(LocalDateTime purchasedAt) { this.purchasedAt = purchasedAt; }
}

