package com.eventsystem.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Tracks customer-saved events for quick access.
 */
public class Favorite {

    private long id;
    private long customerId;
    private long eventId;
    private LocalDateTime createdAt;

    public Favorite() {
        // Default constructor for frameworks
    }

    public Favorite(long id, long customerId, long eventId, LocalDateTime createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.eventId = eventId;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public long getEventId() {
        return eventId;
    }

    public void setEventId(long eventId) {
        this.eventId = eventId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Favorite favorite = (Favorite) o;
        return id == favorite.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
