package com.eventsystem.dto;

/**
 * DTO for event sales summary in analytics.
 */
public class EventSalesSummary {
    private String eventName;
    private int ticketsSold;
    private int remainingCapacity;
    private double revenue;

    public EventSalesSummary() {
    }

    public EventSalesSummary(String eventName, int ticketsSold, int remainingCapacity, double revenue) {
        this.eventName = eventName;
        this.ticketsSold = ticketsSold;
        this.remainingCapacity = remainingCapacity;
        this.revenue = revenue;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public int getTicketsSold() {
        return ticketsSold;
    }

    public void setTicketsSold(int ticketsSold) {
        this.ticketsSold = ticketsSold;
    }

    public int getRemainingCapacity() {
        return remainingCapacity;
    }

    public void setRemainingCapacity(int remainingCapacity) {
        this.remainingCapacity = remainingCapacity;
    }

    public double getRevenue() {
        return revenue;
    }

    public void setRevenue(double revenue) {
        this.revenue = revenue;
    }

    // Record-style accessors for controllers
    public int ticketsSold() {
        return ticketsSold;
    }

    public int ticketsRemaining() {
        return remainingCapacity;
    }

    public java.math.BigDecimal revenueTotal() {
        return java.math.BigDecimal.valueOf(revenue);
    }
}
