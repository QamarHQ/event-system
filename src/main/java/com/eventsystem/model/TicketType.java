package com.eventsystem.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Represents a purchasable ticket option for an event.
 */
public class TicketType {

    private long id;
    private long eventId;
    private String name;
    private BigDecimal price;
    private int capacity;

    public TicketType() {
        // Default constructor for frameworks
    }

    public TicketType(long id, long eventId, String name, BigDecimal price, int capacity) {
        this.id = id;
        this.eventId = eventId;
        this.name = name;
        this.price = price;
        this.capacity = capacity;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getEventId() {
        return eventId;
    }

    public void setEventId(long eventId) {
        this.eventId = eventId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        TicketType that = (TicketType) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name + " ($" + price + ")";
    }
}
