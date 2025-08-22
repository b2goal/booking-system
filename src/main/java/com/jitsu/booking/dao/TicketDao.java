package com.jitsu.booking.dao;

import com.jitsu.booking.config.DatabaseConfig;
import com.jitsu.booking.model.Ticket;
import com.jitsu.booking.util.Constants;
import com.jitsu.booking.util.ResultSetMapper;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class TicketDao {

    private final ResultSetMapper<Ticket> mapper = new ResultSetMapper<>();

    public Optional<Ticket> findById(int id) {
        String sql = "SELECT * FROM tickets WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return mapper.map(rs, Ticket.class).stream().findFirst();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Ticket> findAllAvailable() {
        String sql = "SELECT * FROM tickets WHERE status = ? ORDER BY id ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, Constants.TicketStatus.AVAILABLE);
            try (ResultSet rs = stmt.executeQuery()) {
                return mapper.map(rs, Ticket.class);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Ticket> findAllBySessionId(int sessionId) {
        String sql = "SELECT * FROM tickets WHERE session_id = ? ORDER BY id ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, sessionId);
            try (ResultSet rs = stmt.executeQuery()) {
                return mapper.map(rs, Ticket.class);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Ticket> findAllByDriverId(int driverId) {
        String sql = "SELECT * FROM tickets WHERE user_id = ? ORDER BY id ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, driverId);
            try (ResultSet rs = stmt.executeQuery()) {
                return mapper.map(rs, Ticket.class);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public Ticket create(Ticket ticket) {
        String sql = "INSERT INTO tickets (session_id, zone, target_date) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, ticket.getSessionId());
            stmt.setString(2, ticket.getZone());
            stmt.setObject(3, ticket.getTargetDate());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    ticket.setId(rs.getInt(1));
                    return ticket;
                } else {
                    throw new SQLException("Creating ticket failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Atomically books a ticket for a driver.
     * Only succeeds if the ticket is currently AVAILABLE.
     * @return number of rows affected. 1 if successful, 0 otherwise.
     */
    public int driverBookTicket(int ticketId, int driverId) {
        String sql = "UPDATE tickets SET user_id = ?, status = ?, booked_at = ? WHERE id = ? AND status = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, driverId);
            stmt.setString(2, Constants.TicketStatus.BOOKED);
            stmt.setObject(3, LocalDateTime.now());
            stmt.setInt(4, ticketId);
            stmt.setString(5, Constants.TicketStatus.AVAILABLE);

            return stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Atomically un-books a ticket for a driver.
     * Only succeeds if the ticket is currently booked by this specific driver.
     * @return number of rows affected. 1 if successful, 0 otherwise.
     */
    public int driverUnbookTicket(int ticketId, int driverId) {
        String sql = "UPDATE tickets SET user_id = NULL, status = ?, booked_at = NULL WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, Constants.TicketStatus.AVAILABLE);
            stmt.setInt(2, ticketId);
            stmt.setInt(3, driverId);

            return stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Atomically claims an assignment for a ticket.
     * Only succeeds if the ticket is currently BOOKED by this specific driver
     * and the assignment is not already taken.
     * @return number of rows affected. 1 if successful, 0 otherwise.
     */
    public int driverClaimAssignment(int ticketId, int driverId, int assignmentId) {
        String sql = "UPDATE tickets SET status = ?, assignment_id = ? WHERE id = ? AND user_id = ? AND status = ? AND assignment_id IS NULL";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, Constants.TicketStatus.CLAIMED);
            stmt.setInt(2, assignmentId);
            stmt.setInt(3, ticketId);
            stmt.setInt(4, driverId);
            stmt.setString(5, Constants.TicketStatus.BOOKED);

            return stmt.executeUpdate();
        } catch (SQLException e) {
            // SQL State 23000 is for integrity constraint violation (covers unique key)
            if ("23000".equals(e.getSQLState())) {
                return 0; // Treat as failure, assignment was already taken by another ticket
            }
            throw new RuntimeException(e);
        }
    }

    /**
     * Atomically un-claims an assignment for a driver.
     * Only succeeds if the ticket is currently CLAIMED by this specific driver.
     * @return number of rows affected. 1 if successful, 0 otherwise.
     */
    public int driverUnclaimAssignment(int ticketId, int driverId) {
        String sql = "UPDATE tickets SET status = ?, assignment_id = NULL WHERE id = ? AND user_id = ? AND status = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, Constants.TicketStatus.BOOKED);
            stmt.setInt(2, ticketId);
            stmt.setInt(3, driverId);
            stmt.setString(4, Constants.TicketStatus.CLAIMED);

            return stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public int expireAvailableTickets() {
        String sql = "UPDATE tickets t " +
                "JOIN booking_sessions bs ON t.session_id = bs.id " +
                "SET t.status = ? " +
                "WHERE t.status = ? AND bs.end_booking_time < NOW()";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, Constants.TicketStatus.EXPIRED);
            stmt.setString(2, Constants.TicketStatus.AVAILABLE);

            return stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void adminUpdateBooking(int ticketId, Integer userId) {
        String sql = "UPDATE tickets SET user_id = ?, status = ?, booked_at = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            LocalDateTime bookedAt = null;
            String status = Constants.TicketStatus.AVAILABLE;

            if (userId != null) {
                status = Constants.TicketStatus.BOOKED;
                bookedAt = LocalDateTime.now();
                stmt.setInt(1, userId);
            } else {
                stmt.setNull(1, Types.INTEGER);
            }
            stmt.setString(2, status);
            stmt.setObject(3, bookedAt);

            stmt.setInt(4, ticketId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void adminUpdateClaim(int ticketId, Integer userId) {
        // If userId is provided, the user must already have the ticket booked.
        // If userId is null, it means un-claiming, returning ticket to BOOKED status.
        String currentStatus = userId != null ? Constants.TicketStatus.BOOKED : Constants.TicketStatus.CLAIMED;
        String newStatus = userId != null ? Constants.TicketStatus.CLAIMED : Constants.TicketStatus.BOOKED;

        String sql = "UPDATE tickets SET status = ? WHERE id = ? AND status = ?";
        if (userId != null) {
            sql += " AND user_id = " + userId; // Ensure the user owns the ticket
        }

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, ticketId);
            stmt.setString(3, currentStatus);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteById(int ticketId) {
        String sql = "DELETE FROM tickets WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ticketId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}