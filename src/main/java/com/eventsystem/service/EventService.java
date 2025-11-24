package com.eventsystem.service;

import com.eventsystem.model.Event;
import com.eventsystem.model.TicketType;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Business operations for browsing and managing events.
 */
public interface EventService {

    Event createEvent(Event event) throws SQLException;

    Event updateEvent(Event event) throws SQLException;

    void deleteEvent(long eventId) throws SQLException;

    List<Event> listAllEvents() throws SQLException;

    List<Event> listEventsForOrganizer(long organizerId) throws SQLException;

    List<Event> searchEvents(String query, LocalDate dateFilter) throws SQLException;

    Event attachTicketTypes(long eventId, List<TicketType> ticketTypes) throws SQLException;
}
