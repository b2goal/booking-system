package com.jitsu.booking.dao;

import com.jitsu.booking.config.DatabaseConfig;
import com.jitsu.booking.model.User;
import com.jitsu.booking.util.ResultSetMapper;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.List;
import java.util.Optional;

public class UserDao {
    private static final int BCRYPT_LOG_ROUNDS = 12;
    private final ResultSetMapper<User> mapper = new ResultSetMapper<>();
    private static final Logger log = LoggerFactory.getLogger(UserDao.class);

    public Optional<User> findByName(String name) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                return mapper.map(rs, User.class).stream().findFirst();
            }
        } catch (SQLException e) {
            log.error("Error finding user by name: {}", name, e);
            throw new RuntimeException(e);
        }
    }
    public User createUser(String name, String rawPassword, String role) {
        String sql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, ?)";
        String passwordHash = BCrypt.hashpw(rawPassword, BCrypt.gensalt(BCRYPT_LOG_ROUNDS));

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, name);
            stmt.setString(2, passwordHash);
            stmt.setString(3, role);
            stmt.executeUpdate();

            // Retrieve the generated ID
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    User newUser = new User();
                    newUser.setId(generatedKeys.getInt(1));
                    newUser.setUsername(name);
                    newUser.setPasswordHash(passwordHash);
                    newUser.setRole(role);
                    return newUser;
                } else {
                    throw new SQLException("Creating user failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            log.error("Error creating user: {}", name, e);
            throw new RuntimeException(e);
        }
    }

    public void deleteById(int userId) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Error deleting user with id: {}", userId, e);
            throw new RuntimeException(e);
        }
    }
}
