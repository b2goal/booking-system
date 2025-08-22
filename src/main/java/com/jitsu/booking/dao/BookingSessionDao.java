package com.jitsu.booking.dao;

import com.jitsu.booking.config.DatabaseConfig;
import com.jitsu.booking.model.BookingSession;
import com.jitsu.booking.util.ResultSetMapper;

import java.sql.*;
import java.util.List;
import java.util.Optional;

public class BookingSessionDao {

    private final ResultSetMapper<BookingSession> mapper = new ResultSetMapper<>();

    public List<BookingSession> findAll() {
        String sql = "SELECT * FROM booking_sessions ORDER BY id DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            return mapper.map(rs, BookingSession.class);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<BookingSession> findById(int id) {
        String sql = "SELECT * FROM booking_sessions WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return mapper.map(rs, BookingSession.class).stream().findFirst();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public BookingSession create(BookingSession session) {
        String sql = "INSERT INTO booking_sessions (name, region_code, target_date, start_booking_time, end_booking_time, latest_cancellation_time, max_tickets_per_driver) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, session.getName());
            stmt.setString(2, session.getRegionCode());
            stmt.setObject(3, session.getTargetDate());
            stmt.setObject(4, session.getStartBookingTime());
            stmt.setObject(5, session.getEndBookingTime());
            stmt.setObject(6, session.getLatestCancellationTime());
            stmt.setInt(7, session.getMaxTicketsPerDriver());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    session.setId(rs.getInt(1));
                    return session;
                } else {
                    throw new SQLException("Creating session failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteById(int id) {
        String sql = "DELETE FROM booking_sessions WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}