package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import monitoring.SystemMetrics;

public class MetricsDAO {

    public void insertMetrics(SystemMetrics metrics) {
        String sql = "INSERT INTO metrics(timestamp, cpu_load, used_memory, total_memory, " +
                "upload_speed, download_speed, disk_usage, gpu_load, power_usage, battery_level) " +
                "VALUES(?,?,?,?,?,?,?,?,?,?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, LocalDateTime.now().toString());
            pstmt.setDouble(2, metrics.getCpuLoad());
            pstmt.setLong(3, metrics.getUsedMemory());
            pstmt.setLong(4, metrics.getTotalMemory());
            pstmt.setDouble(5, metrics.getUploadSpeed());
            pstmt.setDouble(6, metrics.getDownloadSpeed());
            pstmt.setDouble(7, metrics.getDiskUsagePercent());
            pstmt.setDouble(8, metrics.getGpuLoad());
            pstmt.setDouble(9, metrics.getPowerUsage());
            pstmt.setDouble(10, metrics.getBatteryLevel());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Retrieve last N metrics for graphs
    public List<SystemMetricsData> getRecentMetrics(int limit) {
        List<SystemMetricsData> history = new ArrayList<>();
        String sql = "SELECT * FROM metrics ORDER BY id DESC LIMIT ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                SystemMetricsData data = new SystemMetricsData();
                data.timestamp = rs.getString("timestamp");
                data.cpuLoad = rs.getDouble("cpu_load");
                data.gpuLoad = rs.getDouble("gpu_load");
                data.uploadSpeed = rs.getDouble("upload_speed");
                data.downloadSpeed = rs.getDouble("download_speed");
                data.powerUsage = rs.getDouble("power_usage");
                history.add(data);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return history;
    }

    public List<SystemMetricsData> getMetricsByDate(String start, String end) {
        List<SystemMetricsData> history = new ArrayList<>();
        // Assuming timestamp format is yyyy-MM-ddTHH:mm:ss... or just standard string
        // comparison
        String sql = "SELECT * FROM metrics WHERE timestamp >= ? AND timestamp <= ? ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, start);
            pstmt.setString(2, end);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                SystemMetricsData data = new SystemMetricsData();
                data.timestamp = rs.getString("timestamp");
                data.cpuLoad = rs.getDouble("cpu_load");
                data.gpuLoad = rs.getDouble("gpu_load");
                data.uploadSpeed = rs.getDouble("upload_speed");
                data.downloadSpeed = rs.getDouble("download_speed");
                data.powerUsage = rs.getDouble("power_usage");
                data.usedMemory = rs.getLong("used_memory"); // Needed for table
                history.add(data);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return history;
    }

    public void clearMetrics() {
        String sql = "DELETE FROM metrics";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static class SystemMetricsData {
        public String timestamp;
        public double cpuLoad;
        public double gpuLoad;
        public double uploadSpeed;
        public double downloadSpeed;
        public double powerUsage;
        public long usedMemory;

        public String getTimestamp() {
            return timestamp;
        }

        public double getCpuLoad() {
            return cpuLoad;
        }

        public double getGpuLoad() {
            return gpuLoad;
        }

        public double getUploadSpeed() {
            return uploadSpeed;
        }

        public double getDownloadSpeed() {
            return downloadSpeed;
        }

        public double getPowerUsage() {
            return powerUsage;
        }

        public String getUsedMemory() {
            return String.format("%.2f MB", usedMemory / 1024.0 / 1024.0);
        }
    }
}
