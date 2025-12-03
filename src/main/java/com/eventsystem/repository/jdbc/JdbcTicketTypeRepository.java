package com.eventsystem.repository.jdbc;

import com.eventsystem.model.TicketType;
import com.eventsystem.repository.BaseRepository;
import com.eventsystem.repository.TicketTypeRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of TicketTypeRepository for SQLite database.
 */
public class JdbcTicketTypeRepository extends BaseRepository implements TicketTypeRepository {

    @Override
    public void create(TicketType ticketType) {
        String sql = """
                INSERT INTO ticket_types (event_id, name, price, capacity)
                VALUES (?, ?, ?, ?)
                """;
                
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, ticketType.getEventId());
            stmt.setString(2, ticketType.getName());
            stmt.setDouble(3, ticketType.getPrice());
            stmt.setInt(4, ticketType.getCapacity());
            
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        ticketType.setId(keys.getLong(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create ticket type", e);
        }
    }

    @Override
    public void update(TicketType ticketType) {
        String sql = """
                UPDATE ticket_types 
                SET name = ?, price = ?, capacity = ?
                WHERE id = ?
                """;
                
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, ticketType.getName());
            stmt.setDouble(2, ticketType.getPrice());
            stmt.setInt(3, ticketType.getCapacity());
            stmt.setLong(4, ticketType.getId());
            
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update ticket type", e);
        }
    }

    @Override
    public void delete(long ticketTypeId) {
        String sql = "DELETE FROM ticket_types WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, ticketTypeId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete ticket type", e);
        }
    }

    @Override
    public Optional<TicketType> findById(long ticketTypeId) {
        String sql = """
                SELECT tt.*, COALESCE(SUM(p.quantity), 0) as sold_count
                FROM ticket_types tt
                LEFT JOIN purchases p ON tt.id = p.ticket_type_id
                WHERE tt.id = ?
                GROUP BY tt.id
                """;
                
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, ticketTypeId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToTicketType(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find ticket type by id", e);
        }
    }

    @Override
    public List<TicketType> findByEvent(long eventId) {
        String sql = """
                SELECT tt.*, COALESCE(SUM(p.quantity), 0) as sold_count
                FROM ticket_types tt
                LEFT JOIN purchases p ON tt.id = p.ticket_type_id
                WHERE tt.event_id = ?
                GROUP BY tt.id
                ORDER BY tt.price DESC
                """;
                
        List<TicketType> ticketTypes = new ArrayList<>();
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, eventId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                ticketTypes.add(mapResultSetToTicketType(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find ticket types by event", e);
        }
        
        return ticketTypes;
    }

    @Override
    public List<TicketType> findAvailableByEvent(long eventId) {
        String sql = """
                SELECT tt.*, COALESCE(SUM(p.quantity), 0) as sold_count
                FROM ticket_types tt
                LEFT JOIN purchases p ON tt.id = p.ticket_type_id
                WHERE tt.event_id = ?
                GROUP BY tt.id
                HAVING (tt.capacity - COALESCE(SUM(p.quantity), 0)) > 0
                ORDER BY tt.price DESC
                """;
                
        List<TicketType> ticketTypes = new ArrayList<>();
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, eventId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                ticketTypes.add(mapResultSetToTicketType(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find available ticket types", e);
        }
        
        return ticketTypes;
    }

    @Override
    public void updateSoldCount(long ticketTypeId, int soldCount) {
        // This is handled automatically by our queries that calculate sold count from purchases
        // No need to store sold count separately
    }

    @Override
    public int getTotalSoldByEvent(long eventId) {
        String sql = """
                SELECT COALESCE(SUM(p.quantity), 0) as total_sold
                FROM ticket_types tt
                LEFT JOIN purchases p ON tt.id = p.ticket_type_id
                WHERE tt.event_id = ?
                """;
                
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, eventId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("total_sold");
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get total sold by event", e);
        }
    }

    @Override
    public double getTotalRevenueByEvent(long eventId) {
        String sql = """
                SELECT COALESCE(SUM(p.quantity * tt.price), 0.0) as total_revenue
                FROM ticket_types tt
                LEFT JOIN purchases p ON tt.id = p.ticket_type_id
                WHERE tt.event_id = ?
                """;
                
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, eventId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("total_revenue");
            }
            return 0.0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get total revenue by event", e);
        }
    }

    private TicketType mapResultSetToTicketType(ResultSet rs) throws SQLException {
        return new TicketType(
            rs.getLong("id"),
            rs.getLong("event_id"),
            rs.getString("name"),
            rs.getDouble("price"),
            rs.getInt("capacity"),
            rs.getInt("sold_count")
        );
    }
}