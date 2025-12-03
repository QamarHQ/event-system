package com.eventsystem.dto;

/**
 * DTO for sales breakdown by ticket type.
 */
public class SalesByTicketType {
    private String ticketTypeName;
    private int quantitySold;
    private double revenue;

    public SalesByTicketType() {
    }

    public SalesByTicketType(String ticketTypeName, int quantitySold, double revenue) {
        this.ticketTypeName = ticketTypeName;
        this.quantitySold = quantitySold;
        this.revenue = revenue;
    }

    public String getTicketTypeName() {
        return ticketTypeName;
    }

    public void setTicketTypeName(String ticketTypeName) {
        this.ticketTypeName = ticketTypeName;
    }

    public int getQuantitySold() {
        return quantitySold;
    }

    public void setQuantitySold(int quantitySold) {
        this.quantitySold = quantitySold;
    }

    public double getRevenue() {
        return revenue;
    }

    public void setRevenue(double revenue) {
        this.revenue = revenue;
    }

    // Record-style accessors for controllers
    public String ticketTypeName() {
        return ticketTypeName;
    }

    public int ticketsSold() {
        return quantitySold;
    }

    public void setTicketsSold(int ticketsSold) {
        this.quantitySold = ticketsSold;
    }
}
