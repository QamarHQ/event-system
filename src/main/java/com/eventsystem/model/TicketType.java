package com.eventsystem.model;

/**
 * Ticket type entity for events with pricing and capacity information.
 * This allows events to have multiple ticket categories (VIP, General, Premium, etc.)
 */
public class TicketType {
    
    private long id;
    private long eventId;
    private String name;
    private double price;
    private int capacity;
    private int sold;
    
    public TicketType() {
        // Default constructor for frameworks
    }
    
    public TicketType(long eventId, String name, double price, int capacity) {
        this.eventId = eventId;
        this.name = name;
        this.price = price;
        this.capacity = capacity;
        this.sold = 0;
    }
    
    public TicketType(long id, long eventId, String name, double price, int capacity, int sold) {
        this.id = id;
        this.eventId = eventId;
        this.name = name;
        this.price = price;
        this.capacity = capacity;
        this.sold = sold;
    }
    
    // Getters and setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    
    public long getEventId() { return eventId; }
    public void setEventId(long eventId) { this.eventId = eventId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    
    public int getSold() { return sold; }
    public void setSold(int sold) { this.sold = sold; }
    
    // Calculated properties
    public int getRemaining() {
        return capacity - sold;
    }
    
    public double getSalesPercentage() {
        return capacity > 0 ? (double) sold / capacity * 100.0 : 0.0;
    }
    
    public double getRevenue() {
        return sold * price;
    }
    
    public boolean isAvailable() {
        return getRemaining() > 0;
    }
    
    public boolean isSoldOut() {
        return sold >= capacity;
    }
    
    @Override
    public String toString() {
        return String.format("%s - $%.2f (%d/%d sold)", name, price, sold, capacity);
    }
}
