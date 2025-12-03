package com.eventsystem.service;

import com.eventsystem.model.Event;

import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for event operations - implemented by backend team.
 * Frontend controllers call these methods.
 * 
 * IMPLEMENTATION STATUS:
 * - ✅ Created DefaultEventService class
 * - ✅ All CRUD operations implemented (create, update, delete)
 * - ✅ Integrated with JdbcEventRepository for database operations
 * - ✅ Search functionality with date filters implemented
 * - ✅ Organizer-specific event retrieval (findByOrganizer)
 * - Advanced features pending: Business validation, authorization checks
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
    
    // Adapter method for controllers
    default List<Event> listEventsForOrganizer(long organizerId) {
        return getEventsForOrganizer(organizerId);
    }
}
