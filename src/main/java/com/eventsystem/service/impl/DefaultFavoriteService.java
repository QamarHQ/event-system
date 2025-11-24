package com.eventsystem.service.impl;

import com.eventsystem.model.Event;
import com.eventsystem.model.Favorite;
import com.eventsystem.repository.EventRepository;
import com.eventsystem.repository.FavoriteRepository;
import com.eventsystem.service.FavoriteService;

import java.sql.SQLException;
import java.util.List;

/**
 * Default favorite service coordinating favorite repository and event lookups.
 */
public class DefaultFavoriteService implements FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final EventRepository eventRepository;

    public DefaultFavoriteService(FavoriteRepository favoriteRepository, EventRepository eventRepository) {
        this.favoriteRepository = favoriteRepository;
        this.eventRepository = eventRepository;
    }

    @Override
    public void saveFavorite(long customerId, long eventId) throws SQLException {
        Favorite favorite = new Favorite();
        favorite.setCustomerId(customerId);
        favorite.setEventId(eventId);
        // TODO: set createdAt before persistence once repository implementation is ready
        favoriteRepository.save(favorite);
    }

    @Override
    public void removeFavorite(long customerId, long eventId) throws SQLException {
        favoriteRepository.delete(customerId, eventId);
    }

    @Override
    public List<Event> getFavorites(long customerId) throws SQLException {
        var favorites = favoriteRepository.findByCustomer(customerId);
        if (favorites.isEmpty()) {
            return List.of();
        }
        // TODO: fetch associated events using eventRepository once repository implementations are completed
        eventRepository.findAll();
        return List.of();
    }
}
