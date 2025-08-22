package util;

import com.jitsu.booking.config.DatabaseConfig;
import com.jitsu.booking.model.Assignment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

public class TestDatabaseUtil {
    public static void deleteUsersByNames(List<String> usernames) {
        if (usernames == null || usernames.isEmpty()) {
            return;
        }

        // Build a query like "DELETE FROM users WHERE name IN (?, ?, ...)"
        StringBuilder sql = new StringBuilder("DELETE FROM users WHERE username IN (");
        for (int i = 0; i < usernames.size(); i++) {
            sql.append(i == 0 ? "?" : ", ?");
        }
        sql.append(")");

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < usernames.size(); i++) {
                stmt.setString(i + 1, usernames.get(i));
            }

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not delete test users", e);
        }
    }

    public static Assignment createDummyAssignment(String zone, LocalDate targetDate, String routeDetails) {
        String sql = "INSERT INTO assignments (zone, target_date, route_details) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, zone);
            stmt.setObject(2, targetDate);
            stmt.setString(3, routeDetails);
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    Assignment assignment = new Assignment();
                    assignment.setId(rs.getInt(1));
                    assignment.setZone(zone);
                    assignment.setTargetDate(targetDate);
                    assignment.setRouteDetails(routeDetails);
                    return assignment;
                } else {
                    throw new SQLException("Creating assignment failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
