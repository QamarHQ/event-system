package com.eventsystem.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Event model for frontend display - backend team handles persistence details.
 */
public class Event {

    private long id;
    private long organizerId;
    private String name; // Maps to 'title' in database
    private String category;
    private String description;
    private String location; // Maps to 'location_name' in database
    private LocalDate eventDate;
    private boolean isActive = true;
    private List<TicketType> ticketTypes = new ArrayList<>();

    // Additional fields for database compatibility
    private Double latitude;
    private Double longitude;
    private String mapUrl; // Google Maps link

    public Event() {
        // Default constructor for JavaFX
    }

    public Event(long id, String name, String category, String description, String location, LocalDate eventDate) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.location = location;
        this.eventDate = eventDate;
    }

    // Basic getters and setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getOrganizerId() { return organizerId; }
    public void setOrganizerId(long organizerId) { this.organizerId = organizerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }

    public List<TicketType> getTicketTypes() { return ticketTypes; }
    public void setTicketTypes(List<TicketType> ticketTypes) { this.ticketTypes = ticketTypes; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getMapUrl() { return mapUrl; }
    public void setMapUrl(String mapUrl) { this.mapUrl = mapUrl; }

    @Override
    public String toString() {
        return name + " - " + eventDate;
    }
}
