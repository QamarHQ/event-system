package com.example.eventinventory.Model;

import java.time.LocalDateTime;
public class Event {

    public enum EventType {
        CONCERT,
        SPORTS,
        CONFERENCE,
        OTHER
    }

    private Long id;
    private Long organizerId;
    private String name;
    private EventType type;
    private String description;
    private String location;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;

    private int capacityGeneral;
    private int capacityVip;

    private double priceGeneral;
    private double priceVip;

    public Event() {
    }

    public Event(Long id,
                 Long organizerId,
                 String name,
                 EventType type,
                 String description,
                 String location,
                 LocalDateTime startDateTime,
                 LocalDateTime endDateTime,
                 int capacityGeneral,
                 int capacityVip,
                 double priceGeneral,
                 double priceVip) {
        this.id = id;
        this.organizerId = organizerId;
        this.name = name;
        this.type = type;
        this.description = description;
        this.location = location;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.capacityGeneral = capacityGeneral;
        this.capacityVip = capacityVip;
        this.priceGeneral = priceGeneral;
        this.priceVip = priceVip;
    }

    // Getters and setters...

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getOrganizerId() { return organizerId; }
    public void setOrganizerId(Long organizerId) { this.organizerId = organizerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public EventType getType() { return type; }
    public void setType(EventType type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public LocalDateTime getStartDateTime() { return startDateTime; }
    public void setStartDateTime(LocalDateTime startDateTime) { this.startDateTime = startDateTime; }

    public LocalDateTime getEndDateTime() { return endDateTime; }
    public void setEndDateTime(LocalDateTime endDateTime) { this.endDateTime = endDateTime; }

    public int getCapacityGeneral() { return capacityGeneral; }
    public void setCapacityGeneral(int capacityGeneral) { this.capacityGeneral = capacityGeneral; }

    public int getCapacityVip() { return capacityVip; }
    public void setCapacityVip(int capacityVip) { this.capacityVip = capacityVip; }

    public double getPriceGeneral() { return priceGeneral; }
    public void setPriceGeneral(double priceGeneral) { this.priceGeneral = priceGeneral; }

    public double getPriceVip() { return priceVip; }
    public void setPriceVip(double priceVip) { this.priceVip = priceVip; }
}
