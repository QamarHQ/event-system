package com.eventsystem.service;

import com.eventsystem.model.Event;
import com.eventsystem.model.TicketType;

import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for event operations - implemented by backend team.
 * Frontend controllers call these methods.
 * 
 * BACKEND TEAM RESPONSIBILITIES:
 * - TODO: Create EventServiceImpl class
 * - TODO: Implement all CRUD operations with validation
 * - TODO: Add business logic (date validation, capacity checks)
 * - TODO: Handle exceptions and return proper error messages
 * - TODO: Integrate with EventRepository for database operations
 * - TODO: Implement search functionality with filters
 * - TODO: Add authorization (organizers can only edit their events)
 */
public interface EventService {

    // Event CRUD operations
    Event createEvent(Event event);
    Event updateEvent(Event event);
    void deleteEvent(long eventId);
    Event getEventById(long eventId);

    // Event listing and search
    List<Event> getAllEvents();
    List<Event> getEventsForOrganizer(long organizerId);
    List<Event> searchEvents(String query, LocalDate dateFilter);
    
    // Ticket type management
    List<TicketType> getTicketTypesForEvent(long eventId);
    
    // Adapter method for controllers
    default List<Event> listEventsForOrganizer(long organizerId) {
        return getEventsForOrganizer(organizerId);
    }
}
