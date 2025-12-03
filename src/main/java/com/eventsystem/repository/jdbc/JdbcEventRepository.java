package com.eventsystem.repository.jdbc;

import com.eventsystem.config.DatabaseConfig;
import com.eventsystem.model.Event;
import com.eventsystem.model.TicketType;
import com.eventsystem.repository.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of EventRepository - works with actual database schema
 */
public class JdbcEventRepository implements EventRepository {

    private static final Logger logger = LoggerFactory.getLogger(JdbcEventRepository.class);

    // SQL Queries for events table (actual schema)
    private static final String SELECT_ALL_EVENTS = 
        "SELECT id, organizer_id, title, description, category, event_date, location_name, latitude, longitude, map_url, is_active FROM events WHERE is_active = 1 ORDER BY event_date DESC";
    
    private static final String SELECT_EVENT_BY_ID = 
        "SELECT id, organizer_id, title, description, category, event_date, location_name, latitude, longitude, map_url, is_active FROM events WHERE id = ?";
    
    private static final String SELECT_EVENTS_BY_ORGANIZER = 
        "SELECT id, organizer_id, title, description, category, event_date, location_name, latitude, longitude, map_url, is_active FROM events WHERE organizer_id = ? AND is_active = 1";
    
    private static final String INSERT_EVENT = 
        "INSERT INTO events (organizer_id, title, description, category, event_date, location_name, latitude, longitude, map_url, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String UPDATE_EVENT = 
        "UPDATE events SET title = ?, description = ?, category = ?, event_date = ?, location_name = ?, latitude = ?, longitude = ?, map_url = ? WHERE id = ?";
    
    private static final String DELETE_EVENT = 
        "UPDATE events SET is_active = 0 WHERE id = ?";

    // SQL Queries for ticket_types table
    private static final String SELECT_TICKET_TYPES_BY_EVENT = 
        "SELECT id, event_id, name, price, capacity FROM ticket_types WHERE event_id = ?";
    
    private static final String INSERT_TICKET_TYPE = 
        "INSERT INTO ticket_types (event_id, name, price, capacity) VALUES (?, ?, ?, ?)";
    
    private static final String DELETE_TICKET_TYPES_BY_EVENT = 
        "DELETE FROM ticket_types WHERE event_id = ?";

    @Override
    public List<Event> findAll() {
        List<Event> events = new ArrayList<>();
        
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_EVENTS);
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                Event event = mapResultSetToEvent(resultSet);
                loadTicketTypes(event, connection);
                events.add(event);
            }
            
            logger.info("Found {} active events", events.size());
            
        } catch (SQLException e) {
            logger.error("Error finding all events", e);
        }
        
        return events;
    }

    @Override
    public Optional<Event> findById(long id) {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_EVENT_BY_ID)) {
            
            statement.setLong(1, id);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Event event = mapResultSetToEvent(resultSet);
                    loadTicketTypes(event, connection);
                    logger.info("Found event: {}", event.getName());
                    return Optional.of(event);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error finding event by ID: {}", id, e);
        }
        
        return Optional.empty();
    }

    @Override
    public List<Event> findByOrganizer(long organizerId) {
        List<Event> events = new ArrayList<>();
        System.out.println("=== REPOSITORY findByOrganizer CALLED ===");
        System.out.println("Looking for events with organizerId: " + organizerId);
        
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_EVENTS_BY_ORGANIZER)) {
            
            statement.setLong(1, organizerId);
            System.out.println("SQL Query: " + SELECT_EVENTS_BY_ORGANIZER);
            System.out.println("Parameter: organizerId = " + organizerId);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                int rowCount = 0;
                while (resultSet.next()) {
                    rowCount++;
                    System.out.println("Processing row " + rowCount);
                    try {
                        Event event = mapResultSetToEvent(resultSet);
                        System.out.println("Mapped event: " + event.getName());
                        loadTicketTypes(event, connection);
                        events.add(event);
                        System.out.println("Added event to list");
                    } catch (Exception ex) {
                        System.out.println("ERROR mapping event: " + ex.getMessage());
                        ex.printStackTrace();
                    }
                }
                System.out.println("Total rows processed: " + rowCount);
            }
            
            logger.info("Found {} events for organizer {}", events.size(), organizerId);
            System.out.println("Returning " + events.size() + " events");
            
        } catch (SQLException e) {
            System.out.println("SQL ERROR: " + e.getMessage());
            e.printStackTrace();
            logger.error("Error finding events by organizer: {}", organizerId, e);
        }
        
        return events;
    }

    @Override
    public List<Event> search(String query, LocalDate dateFilter) {
        List<Event> events = new ArrayList<>();
        
        StringBuilder sql = new StringBuilder(
            "SELECT id, organizer_id, title, description, category, event_date, location_name, latitude, longitude, map_url, is_active FROM events WHERE is_active = 1");
        
        if (query != null && !query.trim().isEmpty()) {
            sql.append(" AND (title LIKE ? OR description LIKE ? OR category LIKE ?)");
        }
        
        if (dateFilter != null) {
            sql.append(" AND event_date = ?");
        }
        
        sql.append(" ORDER BY event_date");
        
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            
            int paramIndex = 1;
            
            if (query != null && !query.trim().isEmpty()) {
                String searchPattern = "%" + query.trim() + "%";
                statement.setString(paramIndex++, searchPattern);
                statement.setString(paramIndex++, searchPattern);
                statement.setString(paramIndex++, searchPattern);
            }
            
            if (dateFilter != null) {
                statement.setString(paramIndex, dateFilter.toString());
            }
            
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Event event = mapResultSetToEvent(resultSet);
                    loadTicketTypes(event, connection);
                    events.add(event);
                }
            }
            
            logger.info("Found {} events matching search criteria", events.size());
            
        } catch (SQLException e) {
            logger.error("Error searching events", e);
        }
        
        return events;
    }

    @Override
    public void create(Event event) {
        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            
            try {
                // Insert event
                try (PreparedStatement statement = connection.prepareStatement(INSERT_EVENT, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setLong(1, event.getOrganizerId());
                    statement.setString(2, event.getName()); // Maps to 'title'
                    statement.setString(3, event.getDescription());
                    statement.setString(4, event.getCategory());
                    statement.setString(5, event.getEventDate().toString());
                    statement.setString(6, event.getLocation()); // Maps to 'location_name'
                    statement.setObject(7, event.getLatitude());
                    statement.setObject(8, event.getLongitude());
                    statement.setString(9, event.getMapUrl());
                    statement.setInt(10, event.isActive() ? 1 : 0); // SQLite uses INTEGER for boolean
                    
                    int affectedRows = statement.executeUpdate();
                    if (affectedRows == 0) {
                        throw new SQLException("Creating event failed, no rows affected");
                    }
                    
                    try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            event.setId(generatedKeys.getLong(1));
                        } else {
                            throw new SQLException("Creating event failed, no ID obtained");
                        }
                    }
                }
                
                // Insert ticket types
                saveTicketTypes(event, connection);
                
                connection.commit();
                logger.info("Created event: {} with {} ticket types", event.getName(), event.getTicketTypes().size());
                
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
            
        } catch (SQLException e) {
            logger.error("Error creating event: {}", event.getName(), e);
            throw new RuntimeException("Failed to create event", e);
        }
    }

    @Override
    public void update(Event event) {
        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            
            try {
                // Update event
                try (PreparedStatement statement = connection.prepareStatement(UPDATE_EVENT)) {
                    statement.setString(1, event.getName()); // Maps to 'title'
                    statement.setString(2, event.getDescription());
                    statement.setString(3, event.getCategory());
                    statement.setString(4, event.getEventDate().toString());
                    statement.setString(5, event.getLocation()); // Maps to 'location_name'
                    statement.setObject(6, event.getLatitude());
                    statement.setObject(7, event.getLongitude());
                    statement.setString(8, event.getMapUrl());
                    statement.setLong(9, event.getId());
                    
                    statement.executeUpdate();
                }
                
                // Update ticket types (delete and re-insert)
                try (PreparedStatement deleteStmt = connection.prepareStatement(DELETE_TICKET_TYPES_BY_EVENT)) {
                    deleteStmt.setLong(1, event.getId());
                    deleteStmt.executeUpdate();
                }
                
                saveTicketTypes(event, connection);
                
                connection.commit();
                logger.info("Updated event: {}", event.getName());
                
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
            
        } catch (SQLException e) {
            logger.error("Error updating event: {}", event.getName(), e);
            throw new RuntimeException("Failed to update event", e);
        }
    }

    @Override
    public void delete(long id) {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_EVENT)) {
            
            statement.setLong(1, id);
            int affectedRows = statement.executeUpdate();
            
            if (affectedRows > 0) {
                logger.info("Soft deleted event with ID: {}", id);
            } else {
                logger.warn("No event found with ID: {}", id);
            }
            
        } catch (SQLException e) {
            logger.error("Error deleting event: {}", id, e);
            throw new RuntimeException("Failed to delete event", e);
        }
    }

    /**
     * Map database result set to Event object
     */
    private Event mapResultSetToEvent(ResultSet resultSet) throws SQLException {
        Event event = new Event();
        event.setId(resultSet.getLong("id"));
        event.setOrganizerId(resultSet.getLong("organizer_id"));
        event.setName(resultSet.getString("title")); // Database column is 'title'
        event.setDescription(resultSet.getString("description"));
        event.setCategory(resultSet.getString("category"));
        event.setEventDate(LocalDate.parse(resultSet.getString("event_date")));
        event.setLocation(resultSet.getString("location_name")); // Database column is 'location_name'
        
        // SQLite stores boolean as integer (0/1), so use getInt instead of getBoolean
        event.setActive(resultSet.getInt("is_active") == 1);
        
        // Optional geographic coordinates - handle potential NULL or invalid values
        try {
            double lat = resultSet.getDouble("latitude");
            if (!resultSet.wasNull()) {
                event.setLatitude(lat);
            }
        } catch (Exception e) {
            // Latitude is optional, ignore errors
            event.setLatitude(null);
        }
        
        try {
            double lon = resultSet.getDouble("longitude");
            if (!resultSet.wasNull()) {
                event.setLongitude(lon);
            }
        } catch (Exception e) {
            // Longitude is optional, ignore errors
            event.setLongitude(null);
        }
        
        // Load Google Maps URL if available
        try {
            String mapUrl = resultSet.getString("map_url");
            if (!resultSet.wasNull() && mapUrl != null) {
                event.setMapUrl(mapUrl);
            }
        } catch (Exception e) {
            // map_url is optional, ignore errors
            event.setMapUrl(null);
        }
        
        return event;
    }

    /**
     * Load ticket types for an event
     */
    private void loadTicketTypes(Event event, Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_TICKET_TYPES_BY_EVENT)) {
            statement.setLong(1, event.getId());
            
            try (ResultSet resultSet = statement.executeQuery()) {
                List<TicketType> ticketTypes = new ArrayList<>();
                
                while (resultSet.next()) {
                    TicketType ticketType = new TicketType();
                    ticketType.setId(resultSet.getLong("id"));
                    ticketType.setEventId(resultSet.getLong("event_id"));
                    ticketType.setName(resultSet.getString("name"));
                    ticketType.setPrice(resultSet.getBigDecimal("price"));
                    ticketType.setCapacity(resultSet.getInt("capacity"));
                    int totalCapacity = resultSet.getInt("capacity");
                    int soldQuantity = calculateSoldTickets(ticketType.getId());
                    ticketType.setAvailableQuantity(Math.max(0, totalCapacity - soldQuantity));
                    
                    ticketTypes.add(ticketType);
                }
                
                event.setTicketTypes(ticketTypes);
            }
        }
    }

    /**
     * Save ticket types for an event
     */
    private void saveTicketTypes(Event event, Connection connection) throws SQLException {
        if (event.getTicketTypes() == null || event.getTicketTypes().isEmpty()) {
            return;
        }
        
        try (PreparedStatement statement = connection.prepareStatement(INSERT_TICKET_TYPE)) {
            for (TicketType ticketType : event.getTicketTypes()) {
                statement.setLong(1, event.getId());
                statement.setString(2, ticketType.getName());
                statement.setBigDecimal(3, ticketType.getPrice());
                statement.setInt(4, ticketType.getCapacity());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    /**
     * Calculate how many tickets have been sold for a specific ticket type
     */
    private int calculateSoldTickets(long ticketTypeId) {
        String sql = "SELECT COALESCE(SUM(quantity), 0) as sold FROM purchases WHERE ticket_type_id = ? AND status = 'CONFIRMED'";
        
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setLong(1, ticketTypeId);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("sold");
                }
            }
        } catch (SQLException e) {
            logger.warn("Error calculating sold tickets for ticket type {}: {}", ticketTypeId, e.getMessage());
        }
        
        return 0; // Safe fallback
    }
}
