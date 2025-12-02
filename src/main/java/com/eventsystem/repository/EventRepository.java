package com.eventsystem.repository;

import com.eventsystem.model.Event;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Event persistence.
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
