package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {
    private static final String URL = "jdbc:sqlite:resources/database/shadowdesk.db";
    private static Connection connection = null;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Ensure the driver is loaded (modern JDBC often doesn't need this, but good
                // for compatibility)
                try {
                    Class.forName("org.sqlite.JDBC");
                } catch (ClassNotFoundException e) {
                    System.err.println("SQLite JDBC Driver not found. Ensure the library is added.");
                    e.printStackTrace();
                    return null;
                }
                connection = DriverManager.getConnection(URL);
                initializeDatabase();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }

    private static void initializeDatabase() {
        String createAlertsTable = "CREATE TABLE IF NOT EXISTS alerts (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "timestamp TEXT," +
                "severity TEXT," +
                "description TEXT" +
                ");";

        String createLogsTable = "CREATE TABLE IF NOT EXISTS activity_logs (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "timestamp TEXT," +
                "process_name TEXT," +
                "status TEXT" +
                ");";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createAlertsTable);
            stmt.execute(createLogsTable);

            String createMetricsTable = "CREATE TABLE IF NOT EXISTS metrics (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "timestamp TEXT," +
                    "cpu_load REAL," +
                    "used_memory INTEGER," +
                    "total_memory INTEGER," +
                    "upload_speed REAL," +
                    "download_speed REAL," +
                    "disk_usage REAL," +
                    "gpu_load REAL," +
                    "power_usage REAL," +
                    "battery_level REAL" +
                    ");";
            stmt.execute(createMetricsTable);

            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
