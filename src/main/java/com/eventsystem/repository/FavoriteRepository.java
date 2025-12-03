package com.eventsystem.repository;

import com.eventsystem.model.Favorite;

import java.sql.SQLException;
import java.util.List;

/**
 * Persists customer favorites.
 */
public interface FavoriteRepository {

    void save(Favorite favorite) throws SQLException;

    void delete(long customerId, long eventId) throws SQLException;

    List<Favorite> findByCustomer(long customerId) throws SQLException;
    
    boolean isFavorite(long customerId, long eventId) throws SQLException;
}
