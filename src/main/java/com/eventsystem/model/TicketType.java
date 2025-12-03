package com.eventsystem.model;

import java.math.BigDecimal;

/**
 * TicketType model for frontend display - backend team handles persistence details.
 */
public class TicketType {

    private long id;
    private long eventId;
    private String name;
    private BigDecimal price;
    private int capacity;
    private int availableQuantity;

    public TicketType() {
        // Default constructor for JavaFX
    }

    public TicketType(String name, BigDecimal price, int capacity) {
        this.name = name;
        this.price = price;
        this.capacity = capacity;
        this.availableQuantity = capacity;
    }

    // Basic getters and setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getEventId() { return eventId; }
    public void setEventId(long eventId) { this.eventId = eventId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(int availableQuantity) { this.availableQuantity = availableQuantity; }

    @Override
    public String toString() {
        return name + " - $" + price + " (" + availableQuantity + " available)";
    }
}
