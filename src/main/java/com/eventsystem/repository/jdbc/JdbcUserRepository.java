package com.eventsystem.repository.jdbc;

import com.eventsystem.model.Role;
import com.eventsystem.model.User;
import com.eventsystem.repository.BaseRepository;
import com.eventsystem.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of the UserRepository contract.
 */
public class JdbcUserRepository extends BaseRepository implements UserRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(JdbcUserRepository.class);

    private static final String INSERT_SQL = "INSERT INTO users(full_name, email, password_hash, role, created_at) VALUES(?,?,?,?,?)";
    private static final String SELECT_BY_EMAIL_SQL = "SELECT * FROM users WHERE email = ?";
    private static final String SELECT_ORGANIZERS_SQL = "SELECT * FROM users WHERE role = 'ORGANIZER'";
    private static final String SELECT_CUSTOMERS_SQL = "SELECT * FROM users WHERE role = 'CUSTOMER'";

    @Override
    public void create(User user) throws SQLException {
        LOGGER.debug("Creating user {}", user.getEmail());
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
            statement.setString(1, user.getFullName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getRole().name());
            statement.setObject(5, user.getCreatedAt());
            statement.executeUpdate();
        }
    }

    @Override
    public Optional<User> findByEmail(String email) throws SQLException {
        LOGGER.debug("Finding user by email {}", email);
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_EMAIL_SQL)) {
            statement.setString(1, email);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public List<User> findAllOrganizers() throws SQLException {
        return executeUserQuery(SELECT_ORGANIZERS_SQL);
    }

    @Override
    public List<User> findAllCustomers() throws SQLException {
        return executeUserQuery(SELECT_CUSTOMERS_SQL);
    }

    private List<User> executeUserQuery(String sql) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            List<User> users = new ArrayList<>();
            while (rs.next()) {
                users.add(mapRow(rs));
            }
            return users;
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(Role.valueOf(rs.getString("role")));
        user.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        return user;
    }
}
