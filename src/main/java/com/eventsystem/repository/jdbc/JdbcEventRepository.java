package com.eventsystem.repository.jdbc;

import com.eventsystem.model.Event;
import com.eventsystem.repository.BaseRepository;
import com.eventsystem.repository.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC-backed event repository implementation.
 */
public class JdbcEventRepository extends BaseRepository implements EventRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(JdbcEventRepository.class);

    private static final String INSERT_SQL = "INSERT INTO events(name, category, description, location, event_date, organizer_id) VALUES(?,?,?,?,?,?)";
    private static final String UPDATE_SQL = "UPDATE events SET name=?, category=?, description=?, location=?, event_date=? WHERE id=?";
    private static final String DELETE_SQL = "DELETE FROM events WHERE id=?";
    private static final String SELECT_ALL_SQL = "SELECT * FROM events";
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM events WHERE id=?";
    private static final String SELECT_BY_ORGANIZER_SQL = "SELECT * FROM events WHERE organizer_id=?";
    private static final String SEARCH_SQL = "SELECT * FROM events WHERE (LOWER(name) LIKE ? OR LOWER(category) LIKE ?) AND event_date >= ?";

    @Override
    public void create(Event event) throws SQLException {
        LOGGER.debug("Creating event {}", event.getName());
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
            bindStatement(event, statement);
            statement.setLong(6, event.getOrganizerId());
            statement.executeUpdate();
        }
    }

    @Override
    public void update(Event event) throws SQLException {
        LOGGER.debug("Updating event {}", event.getId());
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
            statement.setString(1, event.getName());
            statement.setString(2, event.getCategory());
            statement.setString(3, event.getDescription());
            statement.setString(4, event.getLocation());
            statement.setObject(5, event.getEventDate());
            statement.setLong(6, event.getId());
            statement.executeUpdate();
        }
    }

    @Override
    public void delete(long eventId) throws SQLException {
        LOGGER.debug("Deleting event {}", eventId);
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {
            statement.setLong(1, eventId);
            statement.executeUpdate();
        }
    }

    @Override
    public Optional<Event> findById(long eventId) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID_SQL)) {
            statement.setLong(1, eventId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public List<Event> findAll() throws SQLException {
        return executeListQuery(SELECT_ALL_SQL, null);
    }

    @Override
    public List<Event> findByOrganizer(long organizerId) throws SQLException {
        return executeListQuery(SELECT_BY_ORGANIZER_SQL, organizerId);
    }

    @Override
    public List<Event> search(String query, LocalDate dateFilter) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SEARCH_SQL)) {
            String wildcard = "%" + query.toLowerCase() + "%";
            statement.setString(1, wildcard);
            statement.setString(2, wildcard);
            statement.setObject(3, dateFilter);
            try (ResultSet rs = statement.executeQuery()) {
                List<Event> events = new ArrayList<>();
                while (rs.next()) {
                    events.add(mapRow(rs));
                }
                return events;
            }
        }
    }

    private List<Event> executeListQuery(String sql, Long organizerId) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (organizerId != null) {
                statement.setLong(1, organizerId);
            }
            try (ResultSet rs = statement.executeQuery()) {
                List<Event> events = new ArrayList<>();
                while (rs.next()) {
                    events.add(mapRow(rs));
                }
                return events;
            }
        }
    }

    private void bindStatement(Event event, PreparedStatement statement) throws SQLException {
        statement.setString(1, event.getName());
        statement.setString(2, event.getCategory());
        statement.setString(3, event.getDescription());
        statement.setString(4, event.getLocation());
        statement.setObject(5, event.getEventDate());
    }

    private Event mapRow(ResultSet rs) throws SQLException {
        Event event = new Event();
        event.setId(rs.getLong("id"));
        event.setName(rs.getString("name"));
        event.setCategory(rs.getString("category"));
        event.setDescription(rs.getString("description"));
        event.setLocation(rs.getString("location"));
        event.setEventDate(rs.getObject("event_date", LocalDate.class));
        event.setOrganizerId(rs.getLong("organizer_id"));
        return event;
    }
}
