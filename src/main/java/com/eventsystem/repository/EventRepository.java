package com.eventsystem.repository;

import com.eventsystem.model.Event;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Event persistence - implemented by database team.
 * 
 * DATABASE TEAM RESPONSIBILITIES:
 * - TODO: Create EventRepositoryImpl class with JDBC implementation
 * - TODO: Design Events table schema (id, organizer_id, name, category, description, location, event_date, created_at)
 * - TODO: Design TicketTypes table (id, event_id, name, price, capacity, available_quantity)
 * - TODO: Add foreign key constraints (organizer_id -> users.id)
 * - TODO: Create indexes for performance (organizer_id, event_date, category)
 * - TODO: Implement search functionality with LIKE queries
 * - TODO: Add date range filtering and sorting
 * - TODO: Handle concurrent access to ticket inventory
 */
public interface EventRepository {

    // Event CRUD operations
    void create(Event event);
    void update(Event event);
    void delete(long eventId);
    Optional<Event> findById(long eventId);

    // Event queries
    List<Event> findAll();
    List<Event> findByOrganizer(long organizerId);
    List<Event> search(String query, LocalDate dateFilter);
}
