package com.eventsystem.dto;

/**
 * DTO for transaction records displayed in analytics dashboards.
 */
public class TransactionRecord {
    private String eventName;
    private String customerName;
    private String ticketType;
    private int quantity;
    private double amount;
    private String date;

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
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getTicketType() {
        return ticketType;
    }

    public void setTicketType(String ticketType) {
        this.ticketType = ticketType;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
