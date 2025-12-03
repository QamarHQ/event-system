package com.eventsystem.repository.jdbc;

import com.eventsystem.model.User;
import com.eventsystem.repository.BaseRepository;
import com.eventsystem.repository.UserRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Minimal JDBC-backed user repository aligned with the simplified User model (works with SQLite).
 */
public class JdbcUserRepository extends BaseRepository implements UserRepository {

    @Override
    public void create(User user) {
    System.out.println("=== JdbcUserRepository.create() CALLED ===");
    System.out.println("Creating user: " + user.getEmail());
    System.out.println("Username: " + user.getUsername());
    System.out.println("Password hash: " + (user.getPasswordHash() != null ? user.getPasswordHash().substring(0, 20) + "..." : "null"));
    
    String sql = """
        INSERT INTO users (full_name, email, username, password_hash, role, created_at)
        VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
        """;
    try (Connection conn = getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            System.out.println("Database connection URL: " + conn.getMetaData().getURL());
            
            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getUsername());
            stmt.setString(4, user.getPasswordHash());
            stmt.setString(5, user.getRole() != null ? user.getRole().name() : null);

            System.out.println("Executing INSERT statement...");
            int affected = stmt.executeUpdate();
            System.out.println("Rows affected: " + affected);
            
            if (affected > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        user.setId(keys.getLong(1));
                        System.out.println("Generated user ID: " + user.getId());
                    }
                }
            }
            
            // Verify the user was saved
            System.out.println("Verifying user was saved...");
            String verifySQL = "SELECT COUNT(*) FROM users WHERE username = ?";
            try (PreparedStatement verifyStmt = conn.prepareStatement(verifySQL)) {
                verifyStmt.setString(1, user.getUsername());
                try (ResultSet rs = verifyStmt.executeQuery()) {
                    if (rs.next()) {
                        int count = rs.getInt(1);
                        System.out.println("Verification: Found " + count + " user(s) with username '" + user.getUsername() + "'");
                    }
                }
            }
            
            System.out.println("=== User create() completed successfully ===");
        } catch (SQLException e) {
            System.err.println("SQLException during user creation: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to create user " + user.getEmail(), e);
        }
    }

    @Override
    public Optional<User> findById(long id) {
        String sql = baseSelect() + " WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return single(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user " + id, e);
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = baseSelect() + " WHERE email = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            return single(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by email " + email, e);
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = baseSelect() + " WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            return single(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by username " + username, e);
        }
    }

    @Override
    public void update(User user) {
        String sql = """
                UPDATE users SET full_name = ?, email = ?, username = ?, password_hash = ?, role = ?, updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getUsername());
            stmt.setString(4, user.getPasswordHash());
            stmt.setString(5, user.getRole() != null ? user.getRole().name() : null);
            stmt.setLong(6, user.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update user " + user.getId(), e);
        }
    }

    @Override
    public void delete(long userId) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete user " + userId, e);
        }
    }

    @Override
    public List<User> findAllOrganizers() {
        return findByRole(User.Role.ORGANIZER);
    }

    @Override
    public List<User> findAllCustomers() {
        return findByRole(User.Role.CUSTOMER);
    }

    @Override
    public boolean emailExists(String email) {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check email " + email, e);
        }
    }

    @Override
    public boolean usernameExists(String username) {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check username " + username, e);
        }
    }

    public String getPasswordHash(String username) {
        String sql = "SELECT password_hash FROM users WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("password_hash");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load password hash for " + username, e);
        }
        return null;
    }

    public void createWithPasswordHash(User user, String passwordHash) {
        user.setPasswordHash(passwordHash);
        create(user);
    }

    private List<User> findByRole(User.Role role) {
        String sql = baseSelect() + " WHERE role = ?";
        List<User> users = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, role.name());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load users by role", e);
        }
        return users;
    }

    private Optional<User> single(PreparedStatement stmt) throws SQLException {
        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    private String baseSelect() {
        return """
                SELECT id, full_name, email, username, password_hash, role, created_at
                FROM users
                """;
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        String role = rs.getString("role");
        if (role != null) {
            user.setRole(User.Role.valueOf(role));
        }
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            user.setCreatedAt(created.toLocalDateTime());
        }
        return user;
    }
}
