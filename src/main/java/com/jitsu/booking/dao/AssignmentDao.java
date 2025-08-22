package com.jitsu.booking.dao;

import com.jitsu.booking.config.DatabaseConfig;
import com.jitsu.booking.model.Assignment;
import com.jitsu.booking.util.ResultSetMapper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class AssignmentDao {

    private final ResultSetMapper<Assignment> mapper = new ResultSetMapper<>();

    public Optional<Assignment> findById(int id) {
        String sql = "SELECT * FROM assignments WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return mapper.map(rs, Assignment.class).stream().findFirst();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
