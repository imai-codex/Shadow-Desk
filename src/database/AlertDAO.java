package database;

import model.Alert;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AlertDAO {

    public void insertAlert(Alert alert) {
        String sql = "INSERT INTO alerts(timestamp, severity, description) VALUES(?,?,?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, alert.getTimestamp());
            pstmt.setString(2, alert.getSeverity());
            pstmt.setString(3, alert.getDescription());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public List<Alert> getAllAlerts() {
        String sql = "SELECT id, timestamp, severity, description FROM alerts ORDER BY id DESC";
        List<Alert> alerts = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                alerts.add(new Alert(
                        rs.getInt("id"),
                        rs.getString("timestamp"),
                        rs.getString("severity"), // Fixed column index issue by using name
                        rs.getString("description")));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return alerts;
    }

    public void deleteAllAlerts() {
        String sql = "DELETE FROM alerts";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
