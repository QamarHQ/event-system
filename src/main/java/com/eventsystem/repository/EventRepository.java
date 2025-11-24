package com.eventsystem.repository;

import com.eventsystem.model.Event;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * CRUD interface for events.
 */
public interface EventRepository {

    void create(Event event) throws SQLException;

    void update(Event event) throws SQLException;

    void delete(long eventId) throws SQLException;

    Optional<Event> findById(long eventId) throws SQLException;

    List<Event> findAll() throws SQLException;

    List<Event> findByOrganizer(long organizerId) throws SQLException;

    List<Event> search(String query, LocalDate dateFilter) throws SQLException;
}
