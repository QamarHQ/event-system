package com.eventsystem.repository.jdbc;

import com.eventsystem.model.Event;
import com.eventsystem.model.TicketType;
import com.eventsystem.repository.BaseRepository;
import com.eventsystem.repository.EventRepository;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of EventRepository using SQLite.
 */
public class JdbcEventRepository extends BaseRepository implements EventRepository {

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Override
    public void create(Event event) {
        String sql = "INSERT INTO events (organizer_id, title, description, category, event_date, " +
                     "location_name, latitude, longitude, is_active) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, event.getOrganizerId());
            stmt.setString(2, event.getName());
            stmt.setString(3, event.getDescription());
            stmt.setString(4, event.getCategory());
            stmt.setString(5, event.getEventDate().atStartOfDay().format(ISO_FORMATTER));
            stmt.setString(6, event.getLocation());
            stmt.setNull(7, Types.REAL); // latitude
            stmt.setNull(8, Types.REAL); // longitude
            stmt.setInt(9, 1); // is_active = true
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    event.setId(rs.getLong(1));
                }
            }
            
            // Save ticket types if any
            if (event.getTicketTypes() != null && !event.getTicketTypes().isEmpty()) {
                saveTicketTypes(event.getId(), event.getTicketTypes());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create event: " + event.getName(), e);
        }
    }

    @Override
    public void update(Event event) {
        String sql = "UPDATE events SET title = ?, description = ?, category = ?, event_date = ?, " +
                     "location_name = ? WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, event.getName());
            stmt.setString(2, event.getDescription());
            stmt.setString(3, event.getCategory());
            stmt.setString(4, event.getEventDate().atStartOfDay().format(ISO_FORMATTER));
            stmt.setString(5, event.getLocation());
            stmt.setLong(6, event.getId());
            
            stmt.executeUpdate();
            
            // Update ticket types - delete existing and re-insert
            if (event.getTicketTypes() != null && !event.getTicketTypes().isEmpty()) {
                deleteTicketTypes(event.getId());
                saveTicketTypes(event.getId(), event.getTicketTypes());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update event: " + event.getId(), e);
        }
    }

    @Override
    public void delete(long eventId) {
        String sql = "DELETE FROM events WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, eventId);
            stmt.executeUpdate();
            // Ticket types will be deleted via CASCADE
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete event: " + eventId, e);
        }
    }

    @Override
    public Optional<Event> findById(long eventId) {
        String sql = "SELECT id, organizer_id, title, description, category, event_date, " +
                     "location_name, latitude, longitude, is_active FROM events WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, eventId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Event event = mapRowToEvent(rs);
                    // Load ticket types
                    event.setTicketTypes(findTicketTypesByEventId(eventId));
                    return Optional.of(event);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find event by id: " + eventId, e);
        }
        
        return Optional.empty();
    }

    @Override
    public List<Event> findAll() {
        String sql = "SELECT id, organizer_id, title, description, category, event_date, " +
                     "location_name, latitude, longitude, is_active FROM events WHERE is_active = 1 " +
                     "ORDER BY event_date ASC";
        return findEventsByQuery(sql);
    }

    @Override
    public List<Event> findByOrganizer(long organizerId) {
        String sql = "SELECT id, organizer_id, title, description, category, event_date, " +
                     "location_name, latitude, longitude, is_active FROM events WHERE organizer_id = ? " +
                     "ORDER BY event_date ASC";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, organizerId);
            return findEventsByPreparedStatement(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find events by organizer: " + organizerId, e);
        }
    }

    @Override
    public List<Event> search(String query, LocalDate dateFilter) {
        StringBuilder sql = new StringBuilder(
            "SELECT id, organizer_id, title, description, category, event_date, " +
            "location_name, latitude, longitude, is_active FROM events WHERE is_active = 1");
        
        List<Object> params = new ArrayList<>();
        
        if (query != null && !query.trim().isEmpty()) {
            sql.append(" AND (title LIKE ? OR description LIKE ? OR category LIKE ? OR location_name LIKE ?)");
            String searchPattern = "%" + query + "%";
            params.add(searchPattern);
            params.add(searchPattern);
            params.add(searchPattern);
            params.add(searchPattern);
        }
        
        if (dateFilter != null) {
            sql.append(" AND DATE(event_date) = ?");
            params.add(dateFilter.toString());
        }
        
        sql.append(" ORDER BY event_date ASC");
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            return findEventsByPreparedStatement(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to search events", e);
        }
    }

    /**
     * Get ticket types for a specific event.
     */
    public List<TicketType> findTicketTypesByEventId(long eventId) {
        String sql = "SELECT id, event_id, name, price, capacity FROM ticket_types WHERE event_id = ?";
        List<TicketType> ticketTypes = new ArrayList<>();
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, eventId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ticketTypes.add(mapRowToTicketType(rs, eventId));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find ticket types for event: " + eventId, e);
        }
        
        return ticketTypes;
    }

    /**
     * Get remaining capacity for a ticket type.
     */
    public int getRemainingCapacity(long ticketTypeId) {
        String sql = "SELECT tt.capacity - COALESCE(SUM(p.quantity), 0) AS remaining " +
                     "FROM ticket_types tt " +
                     "LEFT JOIN purchases p ON p.ticket_type_id = tt.id " +
                     "WHERE tt.id = ? " +
                     "GROUP BY tt.id, tt.capacity";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, ticketTypeId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("remaining");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get remaining capacity for ticket type: " + ticketTypeId, e);
        }
        
        return 0;
    }

    /**
     * Save ticket types for an event.
     */
    private void saveTicketTypes(long eventId, List<TicketType> ticketTypes) throws SQLException {
        String sql = "INSERT INTO ticket_types (event_id, name, price, capacity) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            for (TicketType ticketType : ticketTypes) {
                stmt.setLong(1, eventId);
                stmt.setString(2, ticketType.getName());
                stmt.setBigDecimal(3, ticketType.getPrice());
                stmt.setInt(4, ticketType.getCapacity());
                stmt.executeUpdate();
                
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        ticketType.setId(rs.getLong(1));
                        ticketType.setEventId(eventId);
                    }
                }
            }
        }
    }

    /**
     * Delete all ticket types for an event.
     */
    private void deleteTicketTypes(long eventId) throws SQLException {
        String sql = "DELETE FROM ticket_types WHERE event_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, eventId);
            stmt.executeUpdate();
        }
    }

    /**
     * Helper method to execute a query and return list of events.
     */
    private List<Event> findEventsByQuery(String sql) {
        List<Event> events = new ArrayList<>();
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Event event = mapRowToEvent(rs);
                event.setTicketTypes(findTicketTypesByEventId(event.getId()));
                events.add(event);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to execute query: " + sql, e);
        }
        
        return events;
    }

    /**
     * Helper method to execute a prepared statement and return list of events.
     */
    private List<Event> findEventsByPreparedStatement(PreparedStatement stmt) throws SQLException {
        List<Event> events = new ArrayList<>();
        
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Event event = mapRowToEvent(rs);
                event.setTicketTypes(findTicketTypesByEventId(event.getId()));
                events.add(event);
            }
        }
        
        return events;
    }

    /**
     * Map a result set row to an Event object.
     */
    private Event mapRowToEvent(ResultSet rs) throws SQLException {
        Event event = new Event();
        event.setId(rs.getLong("id"));
        event.setOrganizerId(rs.getLong("organizer_id"));
        event.setName(rs.getString("title"));
        event.setDescription(rs.getString("description"));
        event.setCategory(rs.getString("category"));
        
        // Parse event_date from ISO format
        String eventDateStr = rs.getString("event_date");
        if (eventDateStr != null) {
            event.setEventDate(LocalDate.parse(eventDateStr.substring(0, 10)));
        }
        
        event.setLocation(rs.getString("location_name"));
        return event;
    }

    /**
     * Map a result set row to a TicketType object.
     */
    private TicketType mapRowToTicketType(ResultSet rs, long eventId) throws SQLException {
        TicketType ticketType = new TicketType();
        ticketType.setId(rs.getLong("id"));
        ticketType.setEventId(eventId);
        ticketType.setName(rs.getString("name"));
        ticketType.setPrice(rs.getBigDecimal("price"));
        ticketType.setCapacity(rs.getInt("capacity"));
        
        // Calculate available quantity
        int remaining = getRemainingCapacity(ticketType.getId());
        ticketType.setAvailableQuantity(remaining);
        
        return ticketType;
    }
}
