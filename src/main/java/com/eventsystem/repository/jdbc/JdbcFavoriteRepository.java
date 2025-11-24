package com.eventsystem.repository.jdbc;

import com.eventsystem.model.Favorite;
import com.eventsystem.repository.BaseRepository;
import com.eventsystem.repository.FavoriteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation for user favorites.
 */
public class JdbcFavoriteRepository extends BaseRepository implements FavoriteRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(JdbcFavoriteRepository.class);

    private static final String INSERT_SQL = "INSERT INTO favorites(customer_id, event_id, created_at) VALUES(?,?,?)";
    private static final String DELETE_SQL = "DELETE FROM favorites WHERE customer_id = ? AND event_id = ?";
    private static final String SELECT_BY_CUSTOMER_SQL = "SELECT * FROM favorites WHERE customer_id = ?";

    @Override
    public void save(Favorite favorite) throws SQLException {
        LOGGER.debug("Saving favorite event {} for customer {}", favorite.getEventId(), favorite.getCustomerId());
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
            statement.setLong(1, favorite.getCustomerId());
            statement.setLong(2, favorite.getEventId());
            statement.setObject(3, favorite.getCreatedAt());
            statement.executeUpdate();
        }
    }

    @Override
    public void delete(long customerId, long eventId) throws SQLException {
        LOGGER.debug("Removing favorite event {} for customer {}", eventId, customerId);
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {
            statement.setLong(1, customerId);
            statement.setLong(2, eventId);
            statement.executeUpdate();
        }
    }

    @Override
    public List<Favorite> findByCustomer(long customerId) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_CUSTOMER_SQL)) {
            statement.setLong(1, customerId);
            try (ResultSet rs = statement.executeQuery()) {
                List<Favorite> favorites = new ArrayList<>();
                while (rs.next()) {
                    favorites.add(mapRow(rs));
                }
                return favorites;
            }
        }
    }

    private Favorite mapRow(ResultSet rs) throws SQLException {
        Favorite favorite = new Favorite();
        favorite.setId(rs.getLong("id"));
        favorite.setCustomerId(rs.getLong("customer_id"));
        favorite.setEventId(rs.getLong("event_id"));
        favorite.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        return favorite;
    }
}
