package com.eventsystem.model;

import javafx.collections.ObservableList;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents an event listed by an organizer.
 */
public class Event {

    private long id;
    private long organizerId;
    private String name;
    private String category;
    private String description;
    private String location;
    private LocalDate eventDate;
    private LocalDateTime createdAt;
    private List<TicketType> ticketTypes = new ArrayList<>();
    private List<String> imageUrls = new ArrayList<>();

    public Event() {
        // Default constructor for frameworks
    }

    public Event(long id, long organizerId, String name, String category, String description, String location,
                 LocalDate eventDate, LocalDateTime createdAt) {
        this.id = id;
        this.organizerId = organizerId;
        this.name = name;
        this.category = category;
        this.description = description;
        this.location = location;
        this.eventDate = eventDate;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getOrganizerId() {
        return organizerId;
    }

    public void setOrganizerId(long organizerId) {
        this.organizerId = organizerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<TicketType> getTicketTypes() {
        return ticketTypes;
    }

    public void setTicketTypes(List<TicketType> ticketTypes) {
        this.ticketTypes = ticketTypes;
    }

    public void setTicketTypes(ObservableList<TicketType> ticketTypes) {
        this.ticketTypes = new ArrayList<>(ticketTypes);
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Event event = (Event) o;
        return id == event.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
