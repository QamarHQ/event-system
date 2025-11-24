package com.eventsystem.service;

import com.eventsystem.model.Event;

import java.sql.SQLException;
import java.util.List;

/**
 * Supports saving and removing favorite events.
 */
public interface FavoriteService {

    void saveFavorite(long customerId, long eventId) throws SQLException;

    void removeFavorite(long customerId, long eventId) throws SQLException;

    List<Event> getFavorites(long customerId) throws SQLException;
}
