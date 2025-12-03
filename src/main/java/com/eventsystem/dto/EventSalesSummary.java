package com.eventsystem.dto;

/**
 * DTO for event sales summary in analytics.
 */
public class EventSalesSummary {
    private long eventId;
    private String eventName;
    private int ticketsSold;
    private int remainingCapacity;
    private int totalCapacity;
    private double revenue;
    private int vipTicketsSold;
    private int generalTicketsSold;
    private int vipCapacity;
    private int generalCapacity;
    private double vipRevenue;
    private double generalRevenue;

    public EventSalesSummary() {
    }

    public EventSalesSummary(long eventId, String eventName, int ticketsSold, int remainingCapacity, 
                           int totalCapacity, double revenue) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.ticketsSold = ticketsSold;
        this.remainingCapacity = remainingCapacity;
        this.totalCapacity = totalCapacity;
        this.revenue = revenue;
    }

    // Enhanced constructor with detailed breakdown
    public EventSalesSummary(long eventId, String eventName, int vipTicketsSold, int generalTicketsSold,
                           int vipCapacity, int generalCapacity, double vipRevenue, double generalRevenue) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.vipTicketsSold = vipTicketsSold;
        this.generalTicketsSold = generalTicketsSold;
        this.vipCapacity = vipCapacity;
        this.generalCapacity = generalCapacity;
        this.vipRevenue = vipRevenue;
        this.generalRevenue = generalRevenue;
        this.ticketsSold = vipTicketsSold + generalTicketsSold;
        this.totalCapacity = vipCapacity + generalCapacity;
        this.remainingCapacity = totalCapacity - ticketsSold;
        this.revenue = vipRevenue + generalRevenue;
    }

    // Getters and setters
    public long getEventId() { return eventId; }
    public void setEventId(long eventId) { this.eventId = eventId; }
    
    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }
    
    public int getTicketsSold() { return ticketsSold; }
    public void setTicketsSold(int ticketsSold) { this.ticketsSold = ticketsSold; }
    
    public int getRemainingCapacity() { return remainingCapacity; }
    public void setRemainingCapacity(int remainingCapacity) { this.remainingCapacity = remainingCapacity; }
    
    public int getTotalCapacity() { return totalCapacity; }
    public void setTotalCapacity(int totalCapacity) { this.totalCapacity = totalCapacity; }
    
    public double getRevenue() { return revenue; }
    public void setRevenue(double revenue) { this.revenue = revenue; }
    
    public int getVipTicketsSold() { return vipTicketsSold; }
    public void setVipTicketsSold(int vipTicketsSold) { this.vipTicketsSold = vipTicketsSold; }
    
    public int getGeneralTicketsSold() { return generalTicketsSold; }
    public void setGeneralTicketsSold(int generalTicketsSold) { this.generalTicketsSold = generalTicketsSold; }
    
    public int getVipCapacity() { return vipCapacity; }
    public void setVipCapacity(int vipCapacity) { this.vipCapacity = vipCapacity; }
    
    public int getGeneralCapacity() { return generalCapacity; }
    public void setGeneralCapacity(int generalCapacity) { this.generalCapacity = generalCapacity; }
    
    public double getVipRevenue() { return vipRevenue; }
    public void setVipRevenue(double vipRevenue) { this.vipRevenue = vipRevenue; }
    
    public double getGeneralRevenue() { return generalRevenue; }
    public void setGeneralRevenue(double generalRevenue) { this.generalRevenue = generalRevenue; }

    // Calculated properties for dashboard
    public double getSalesPercentage() {
        return totalCapacity > 0 ? (double) ticketsSold / totalCapacity * 100.0 : 0.0;
    }
    
    public double getVipSalesPercentage() {
        return vipCapacity > 0 ? (double) vipTicketsSold / vipCapacity * 100.0 : 0.0;
    }
    
    public double getGeneralSalesPercentage() {
        return generalCapacity > 0 ? (double) generalTicketsSold / generalCapacity * 100.0 : 0.0;
    }
    
    public int getVipRemainingCapacity() {
        return vipCapacity - vipTicketsSold;
    }
    
    public int getGeneralRemainingCapacity() {
        return generalCapacity - generalTicketsSold;
    }

    // Record-style accessors for controllers
    public int ticketsSold() { return ticketsSold; }
    public int ticketsRemaining() { return remainingCapacity; }
    public java.math.BigDecimal revenueTotal() { return java.math.BigDecimal.valueOf(revenue); }
}
