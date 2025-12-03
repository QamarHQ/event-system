package com.eventsystem.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * DTO for transaction records displayed in analytics dashboards.
 */
public class TransactionRecord {
    private long orderId;
    private long eventId;
    private String eventName;
    private String customerName;
    private String customerEmail;
    private String ticketType;
    private int quantity;
    private double amount;
    private String date;
    private String time;
    private LocalDateTime purchaseDateTime;
    private String status;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");

    public TransactionRecord() {
    }

    public TransactionRecord(String eventName, String customerName, String ticketType, 
                           int quantity, double amount, String date) {
        this.eventName = eventName;
        this.customerName = customerName;
        this.ticketType = ticketType;
        this.quantity = quantity;
        this.amount = amount;
        this.date = date;
        this.status = "CONFIRMED";
    }
    
    // Enhanced constructor with all fields
    public TransactionRecord(long orderId, long eventId, String eventName, String customerName, 
                           String customerEmail, String ticketType, int quantity, double amount,
                           LocalDateTime purchaseDateTime, String status) {
        this.orderId = orderId;
        this.eventId = eventId;
        this.eventName = eventName;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.ticketType = ticketType;
        this.quantity = quantity;
        this.amount = amount;
        this.purchaseDateTime = purchaseDateTime;
        this.status = status;
        
        if (purchaseDateTime != null) {
            this.date = purchaseDateTime.format(DATE_FORMATTER);
            this.time = purchaseDateTime.format(TIME_FORMATTER);
        }
    }

    // Getters and setters
    public long getOrderId() { return orderId; }
    public void setOrderId(long orderId) { this.orderId = orderId; }
    
    public long getEventId() { return eventId; }
    public void setEventId(long eventId) { this.eventId = eventId; }
    
    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }
    
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    
    public String getTicketType() { return ticketType; }
    public void setTicketType(String ticketType) { this.ticketType = ticketType; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    
    public LocalDateTime getPurchaseDateTime() { return purchaseDateTime; }
    public void setPurchaseDateTime(LocalDateTime purchaseDateTime) { this.purchaseDateTime = purchaseDateTime; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    // Formatted display methods
    public String getFormattedOrderId() {
        return String.format("#%06d", orderId);
    }
    
    public String getFormattedAmount() {
        return String.format("$%.2f", amount);
    }
    
    public String getFormattedDateTime() {
        return purchaseDateTime != null ? purchaseDateTime.format(DATETIME_FORMATTER) : date;
    }
}
