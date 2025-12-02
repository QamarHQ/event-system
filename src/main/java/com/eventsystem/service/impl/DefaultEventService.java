package com.eventsystem.service.impl;

import com.eventsystem.model.Event;
import com.eventsystem.model.TicketType;
import com.eventsystem.repository.EventRepository;
import com.eventsystem.repository.jdbc.JdbcEventRepository;
import com.eventsystem.service.EventService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Default implementation of EventService.
 */
public class DefaultEventService implements EventService {

    private final EventRepository eventRepository;

    public DefaultEventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Override
    public Event createEvent(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }

        // Validate required fields
        if (event.getName() == null || event.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Event name is required");
        }
        if (event.getEventDate() == null) {
            throw new IllegalArgumentException("Event date is required");
        }
        if (event.getOrganizerId() <= 0) {
            throw new IllegalArgumentException("Organizer ID is required");
        }

        eventRepository.create(event);
        return event;
    }

    @Override
    public Event updateEvent(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }
        if (event.getId() <= 0) {
            throw new IllegalArgumentException("Event ID is required for update");
        }

        eventRepository.update(event);
        return event;
    }

    @Override
    public void deleteEvent(long eventId) {
        if (eventId <= 0) {
            throw new IllegalArgumentException("Invalid event ID");
        }

        eventRepository.delete(eventId);
    }

    @Override
    public Event getEventById(long eventId) {
        if (eventId <= 0) {
            return null;
        }

        Optional<Event> event = eventRepository.findById(eventId);
        return event.orElse(null);
    }

    @Override
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    @Override
    public List<Event> getEventsForOrganizer(long organizerId) {
        if (organizerId <= 0) {
            throw new IllegalArgumentException("Invalid organizer ID");
        }

        return eventRepository.findByOrganizer(organizerId);
    }

    @Override
    public List<Event> searchEvents(String query, LocalDate dateFilter) {
        return eventRepository.search(query, dateFilter);
    }

    @Override
    public List<TicketType> getTicketTypesForEvent(long eventId) {
        if (eventId <= 0) {
            throw new IllegalArgumentException("Invalid event ID");
        }

        if (eventRepository instanceof JdbcEventRepository) {
            return ((JdbcEventRepository) eventRepository).findTicketTypesByEventId(eventId);
        }

        return List.of();
    }
}
