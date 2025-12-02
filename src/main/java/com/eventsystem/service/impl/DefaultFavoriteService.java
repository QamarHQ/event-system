package com.eventsystem.service.impl;

import com.eventsystem.model.Event;
import com.eventsystem.model.Favorite;
import com.eventsystem.model.User;
import com.eventsystem.repository.EventRepository;
import com.eventsystem.repository.FavoriteRepository;
import com.eventsystem.repository.jdbc.JdbcFavoriteRepository;
import com.eventsystem.service.FavoriteService;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Default implementation of FavoriteService.
 */
public class DefaultFavoriteService implements FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final EventRepository eventRepository;

    public DefaultFavoriteService(FavoriteRepository favoriteRepository, EventRepository eventRepository) {
        this.favoriteRepository = favoriteRepository;
        this.eventRepository = eventRepository;
    }

    @Override
    public void addToFavorites(User user, Event event) {
        if (user == null || event == null) {
            throw new IllegalArgumentException("User and event are required");
        }

        Favorite favorite = new Favorite();
        favorite.setCustomerId(user.getId());
        favorite.setEventId(event.getId());
        favorite.setCreatedAt(LocalDateTime.now());

        try {
            favoriteRepository.save(favorite);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to add favorite", e);
        }
    }

    @Override
    public void removeFromFavorites(User user, Event event) {
        if (user == null || event == null) {
            throw new IllegalArgumentException("User and event are required");
        }

        try {
            favoriteRepository.delete(user.getId(), event.getId());
        } catch (SQLException e) {
            throw new RuntimeException("Failed to remove favorite", e);
        }
    }

    @Override
    public List<Event> getFavoriteEvents(long userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        try {
            List<Favorite> favorites = favoriteRepository.findByCustomer(userId);
            List<Event> events = new ArrayList<>();

            for (Favorite favorite : favorites) {
                eventRepository.findById(favorite.getEventId()).ifPresent(events::add);
            }

            return events;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get favorite events", e);
        }
    }

    @Override
    public boolean isFavorite(long userId, long eventId) {
        if (userId <= 0 || eventId <= 0) {
            return false;
        }

        try {
            if (favoriteRepository instanceof JdbcFavoriteRepository) {
                return ((JdbcFavoriteRepository) favoriteRepository).isFavorite(userId, eventId);
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check favorite status", e);
        }
    }

    @Override
    public void removeFavorite(long userId, long eventId) {
        try {
            favoriteRepository.delete(userId, eventId);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to remove favorite", e);
        }
    }
}
