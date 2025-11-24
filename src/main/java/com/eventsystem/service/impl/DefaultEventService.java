package com.eventsystem.service.impl;

import com.eventsystem.model.Event;
import com.eventsystem.model.TicketType;
import com.eventsystem.repository.EventRepository;
import com.eventsystem.service.EventService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Default event manager delegating to repository layer.
 */
public class DefaultEventService implements EventService {

    private final EventRepository eventRepository;

    public DefaultEventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Override
    public Event createEvent(Event event) throws SQLException {
        validateEvent(event);
        eventRepository.create(event);
        return event;
    }

    @Override
    public Event updateEvent(Event event) throws SQLException {
        validateEvent(event);
        eventRepository.update(event);
        return event;
    }

    @Override
    public void deleteEvent(long eventId) throws SQLException {
        eventRepository.delete(eventId);
    }

    @Override
    public List<Event> listAllEvents() throws SQLException {
        return eventRepository.findAll();
    }

    @Override
    public List<Event> listEventsForOrganizer(long organizerId) throws SQLException {
        return eventRepository.findByOrganizer(organizerId);
    }

    @Override
    public List<Event> searchEvents(String query, LocalDate dateFilter) throws SQLException {
        return eventRepository.search(query, dateFilter);
    }

    @Override
    public Event attachTicketTypes(long eventId, List<TicketType> ticketTypes) throws SQLException {
        Event event = eventRepository.findById(eventId).orElseThrow();
        event.setTicketTypes(ticketTypes);
        eventRepository.update(event);
        return event;
    }

    private void validateEvent(Event event) {
        if (event.getName() == null || event.getName().isBlank()) {
            throw new IllegalArgumentException("Event name is required");
        }
        if (event.getEventDate() == null || event.getEventDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Event date must be in the future");
        }
    }
}
