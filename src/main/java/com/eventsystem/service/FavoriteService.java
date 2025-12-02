package com.eventsystem.service;

import com.eventsystem.model.Event;
import com.eventsystem.model.User;

import java.util.List;

/**
 * Service interface for favorite/liked events - implemented by backend team.
 * Frontend controllers call these methods.
 */
public interface FavoriteService {

    // Favorite operations
    void addToFavorites(User user, Event event);
    void removeFromFavorites(User user, Event event);
    List<Event> getFavoriteEvents(long userId);
    
    // Check if event is favorited
    boolean isFavorite(long userId, long eventId);
    
    // Adapter methods for controllers
    default void removeFavorite(long userId, long eventId) {
        // Controllers call this, so we need a default implementation
        // that throws UnsupportedOperationException if not overridden
        throw new UnsupportedOperationException("removeFavorite not implemented");
    }
    
    default List<Event> getFavorites(long userId) {
        return getFavoriteEvents(userId);
    }
}
