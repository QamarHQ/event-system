package com.eventsystem.repository.jdbc;

import com.eventsystem.model.Event;
import com.eventsystem.repository.BaseRepository;
import com.eventsystem.repository.EventRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Minimal JDBC-backed event repository aligned with the simplified Event model (works with SQLite).
 */
public class JdbcEventRepository extends BaseRepository implements EventRepository {

    @Override
    public void create(Event event) {
    String sql = """
        INSERT INTO events (organizer_id, name, type, description, location, start_time, end_time,
                    capacity_general, capacity_vip, price_general, price_vip, image_url)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
    try (Connection conn = getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            bindCommonFields(stmt, event);

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        event.setId(keys.getLong(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create event", e);
        }
    }

    @Override
    public void update(Event event) {
        String sql = """
                UPDATE events
                SET organizer_id = ?, name = ?, type = ?, description = ?, location = ?, start_time = ?, end_time = ?,
                    capacity_general = ?, capacity_vip = ?, price_general = ?, price_vip = ?, image_url = ?
                WHERE id = ?
                """;
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindCommonFields(stmt, event);
            stmt.setLong(13, event.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update event " + event.getId(), e);
        }
    }

    @Override
    public void delete(long eventId) {
        String sql = "DELETE FROM events WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, eventId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete event " + eventId, e);
        }
    }

    @Override
    public Optional<Event> findById(long eventId) {
        String sql = """
                SELECT id, organizer_id, name, type, description, location, start_time, end_time,
                       capacity_general, capacity_vip, price_general, price_vip, image_url
                FROM events WHERE id = ?
                """;
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, eventId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load event " + eventId, e);
        }
        return Optional.empty();
    }

    @Override
    public List<Event> findAll() {
        String sql = """
                SELECT id, organizer_id, name, type, description, location, start_time, end_time,
                       capacity_general, capacity_vip, price_general, price_vip, image_url
                FROM events
                ORDER BY start_time ASC
                """;
        return fetchEvents(sql, new Object[0]);
    }

    @Override
    public List<Event> findByOrganizer(long organizerId) {
        String sql = """
                SELECT id, organizer_id, name, type, description, location, start_time, end_time,
                       capacity_general, capacity_vip, price_general, price_vip, image_url
                FROM events
                WHERE organizer_id = ?
                ORDER BY start_time ASC
                """;
        return fetchEvents(sql, new Object[]{organizerId});
    }

    @Override
    public List<Event> search(String query, LocalDate dateFilter) {
        StringBuilder sql = new StringBuilder("""
                SELECT id, organizer_id, name, type, description, location, start_time, end_time,
                       capacity_general, capacity_vip, price_general, price_vip, image_url
                FROM events WHERE 1=1
                """);
        List<Object> params = new ArrayList<>();

            if (query != null && !query.isBlank()) {
            // SQLite doesn't support ILIKE; use lower(...) LIKE for case-insensitive search
            sql.append(" AND (lower(name) LIKE ? OR lower(description) LIKE ? OR lower(location) LIKE ?)");
            String pattern = "%" + query.toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        if (dateFilter != null) {
            sql.append(" AND DATE(start_time) = ?");
            params.add(dateFilter);
        }

        sql.append(" ORDER BY start_time ASC");
        return fetchEvents(sql.toString(), params.toArray());
    }

    private List<Event> fetchEvents(String sql, Object[] params) {
        List<Event> events = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    events.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load events", e);
        }
        return events;
    }

    private void bindCommonFields(PreparedStatement stmt, Event event) throws SQLException {
        stmt.setLong(1, event.getOrganizerId());
        stmt.setString(2, event.getName());
        stmt.setString(3, event.getType() != null ? event.getType().name() : null);
        stmt.setString(4, event.getDescription());
        stmt.setString(5, event.getLocation());
        stmt.setTimestamp(6, event.getStartDateTime() != null ? Timestamp.valueOf(event.getStartDateTime()) : null);
        stmt.setTimestamp(7, event.getEndDateTime() != null ? Timestamp.valueOf(event.getEndDateTime()) : null);
        stmt.setInt(8, event.getCapacityGeneral());
        stmt.setInt(9, event.getCapacityVip());
        stmt.setDouble(10, event.getPriceGeneral());
        stmt.setDouble(11, event.getPriceVip());
        stmt.setString(12, event.getImageUrl());
    }

    private Event mapRow(ResultSet rs) throws SQLException {
        Event event = new Event();
        event.setId(rs.getLong("id"));
        event.setOrganizerId(rs.getLong("organizer_id"));
        event.setName(rs.getString("name"));
        String type = rs.getString("type");
        if (type != null) {
            event.setType(Event.EventType.valueOf(type));
        }
        event.setDescription(rs.getString("description"));
        event.setLocation(rs.getString("location"));
        Timestamp start = rs.getTimestamp("start_time");
        if (start != null) {
            event.setStartDateTime(start.toLocalDateTime());
        }
        Timestamp end = rs.getTimestamp("end_time");
        if (end != null) {
            event.setEndDateTime(end.toLocalDateTime());
        }
        event.setCapacityGeneral(rs.getInt("capacity_general"));
        event.setCapacityVip(rs.getInt("capacity_vip"));
        event.setPriceGeneral(rs.getDouble("price_general"));
        event.setPriceVip(rs.getDouble("price_vip"));
        event.setImageUrl(rs.getString("image_url"));
        return event;
    }
}
