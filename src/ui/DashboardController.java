package ui;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.LineChart;

import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.util.Duration;
import monitoring.SystemMetrics;

import javafx.scene.layout.BorderPane;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.scene.Node;
import javafx.fxml.FXMLLoader;
import java.io.IOException;

public class DashboardController implements Initializable {

    @FXML
    private BorderPane mainLayout;
    @FXML
    private ScrollPane dashboardScroll;
    @FXML
    private VBox dashboardContent;

    @FXML
    private Label cpuLabel;
    @FXML
    private Label memoryLabel;
    @FXML
    private Label netUpLabel;
    @FXML
    private Label netDownLabel;
    @FXML
    private Label signalLabel;
    @FXML
    private Label diskLabel;
    @FXML
    private Label gpuLabel;
    @FXML
    private Label powerLabel;

    @FXML
    private LineChart<String, Number> cpuChart;
    @FXML
    private LineChart<String, Number> gpuChart;
    @FXML
    private LineChart<String, Number> networkChart;
    @FXML
    private LineChart<String, Number> diskChart;
    @FXML
    private LineChart<String, Number> powerChart;

    private XYChart.Series<String, Number> cpuSeries;
    private XYChart.Series<String, Number> gpuSeries;
    private XYChart.Series<String, Number> netUpSeries;
    private XYChart.Series<String, Number> netDownSeries;
    private XYChart.Series<String, Number> diskReadSeries;
    private XYChart.Series<String, Number> diskWriteSeries;
    private XYChart.Series<String, Number> powerSeries;

    // Cache views
    private Node processView;
    private Node alertsView;
    private Node settingsView;
    private Node databaseView;

    private int timeSeconds = 0;
    private static final int MAX_DATA_POINTS = 30;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupCharts();
        startUpdateLoop();
    }

    @FXML
    private void showDashboard() {
        if (mainLayout != null && dashboardScroll != null) {
            mainLayout.setCenter(dashboardScroll);
        }
    }

    @FXML
    private void showProcesses() {
        if (processView == null) {
            processView = loadView("ProcessMonitor.fxml");
        }
        setContent(processView);
    }

    @FXML
    private void showAlerts() {
        if (alertsView == null) {
            alertsView = loadView("Alerts.fxml");
        }
        setContent(alertsView);
    }

    @FXML
    private void showSettings() {
        if (settingsView == null) {
            settingsView = loadView("Settings.fxml");
        }
        setContent(settingsView);
    }

    @FXML
    private void showDatabase() {
        if (databaseView == null) {
            databaseView = loadView("Database.fxml");
        }
        setContent(databaseView);
    }

    private void setContent(Node node) {
        if (mainLayout != null && node != null) {
            mainLayout.setCenter(node);
        }
    }

    private Node loadView(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxml));
            return loader.load();
        } catch (IOException e) {
            e.printStackTrace();
            return new Label("Error loading " + fxml);
        }
    }

    private void setupCharts() {
        cpuSeries = new XYChart.Series<>();
        cpuSeries.setName("CPU Load");
        if (cpuChart != null) {
            cpuChart.getData().add(cpuSeries);
            cpuChart.setCreateSymbols(false);
        }

        gpuSeries = new XYChart.Series<>();
        gpuSeries.setName("GPU Load");
        if (gpuChart != null) {
            gpuChart.getData().add(gpuSeries);
            gpuChart.setCreateSymbols(false);
        }

        netUpSeries = new XYChart.Series<>();
        netUpSeries.setName("Upload (KB/s)");
        netDownSeries = new XYChart.Series<>();
        netDownSeries.setName("Download (KB/s)");
        if (networkChart != null) {
            networkChart.getData().add(netUpSeries);
            networkChart.getData().add(netDownSeries);
            networkChart.setCreateSymbols(false);
        }

        diskReadSeries = new XYChart.Series<>();
        diskReadSeries.setName("Read (MB/s)");
        diskWriteSeries = new XYChart.Series<>();
        diskWriteSeries.setName("Write (MB/s)");
        if (diskChart != null) {
            diskChart.getData().add(diskReadSeries);
            diskChart.getData().add(diskWriteSeries);
            diskChart.setCreateSymbols(false);
        }

        powerSeries = new XYChart.Series<>();
        powerSeries.setName("Power (W)");
        if (powerChart != null) {
            powerChart.getData().add(powerSeries);
            powerChart.setCreateSymbols(false);
        }
    }

    private void startUpdateLoop() {
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> updateMetrics()));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    private void updateMetrics() {
        // Only update charts if the dashboard is visible to save resources
        // However, we want background monitoring, so maybe just skip UI updates?
        // Checking if cpuLabel (part of dashboard) is in scene
        boolean isDashboardVisible = (dashboardScroll != null && dashboardScroll.getParent() != null); // approx check

        SystemMetrics metrics = SystemMetrics.getInstance();

        // Always update text labels if they exist (they might be null if view not
        // loaded?)
        // effectively, if isDashboardVisible, update everything.

        if (isDashboardVisible) {
            if (cpuLabel != null)
                cpuLabel.setText(String.format("%.1f%%", metrics.getCpuLoad()));

            double usedMemGB = metrics.getUsedMemory() / 1024.0 / 1024.0 / 1024.0;
            double totalMemGB = metrics.getTotalMemory() / 1024.0 / 1024.0 / 1024.0;
            if (memoryLabel != null)
                memoryLabel.setText(String.format("%.1f / %.1f GB", usedMemGB, totalMemGB));

            double ulKB = metrics.getUploadSpeed() / 1024.0;
            double dlKB = metrics.getDownloadSpeed() / 1024.0;
            if (netUpLabel != null)
                netUpLabel.setText(String.format("↑ %.1f KB/s", ulKB));
            if (netDownLabel != null)
                netDownLabel.setText(String.format("↓ %.1f KB/s", dlKB));
            if (signalLabel != null)
                signalLabel.setText(String.format("WiFi: %.0f%%", metrics.getSignalStrength()));

            double diskUsedGB = metrics.getUsedDiskSpace() / 1024.0 / 1024.0 / 1024.0;
            double diskTotalGB = metrics.getTotalDiskSpace() / 1024.0 / 1024.0 / 1024.0;
            if (diskLabel != null)
                diskLabel.setText(String.format("%.1f / %.1f GB", diskUsedGB, diskTotalGB));

            if (gpuLabel != null)
                gpuLabel.setText(String.format("%.1f%% (est)", metrics.getGpuLoad()));
            if (powerLabel != null)
                powerLabel.setText(String.format("%.1f W", metrics.getPowerUsage()));

            // Update Charts
            String timePoint = String.valueOf(timeSeconds);

            if (cpuSeries != null)
                cpuSeries.getData().add(new XYChart.Data<>(timePoint, metrics.getCpuLoad()));
            if (gpuSeries != null)
                gpuSeries.getData().add(new XYChart.Data<>(timePoint, metrics.getGpuLoad()));

            if (netUpSeries != null)
                netUpSeries.getData().add(new XYChart.Data<>(timePoint, ulKB));
            if (netDownSeries != null)
                netDownSeries.getData().add(new XYChart.Data<>(timePoint, dlKB));

            double readMB = metrics.getDiskReadBytes() / 1024.0 / 1024.0;
            double writeMB = metrics.getDiskWriteBytes() / 1024.0 / 1024.0;
            if (diskReadSeries != null)
                diskReadSeries.getData().add(new XYChart.Data<>(timePoint, readMB));
            if (diskWriteSeries != null)
                diskWriteSeries.getData().add(new XYChart.Data<>(timePoint, writeMB));

            if (powerSeries != null)
                powerSeries.getData().add(new XYChart.Data<>(timePoint, metrics.getPowerUsage()));

            // Trim Data
            if (cpuSeries != null && cpuSeries.getData().size() > MAX_DATA_POINTS) {
                cpuSeries.getData().remove(0);
                if (gpuSeries != null)
                    gpuSeries.getData().remove(0);
                if (netUpSeries != null)
                    netUpSeries.getData().remove(0);
                if (netDownSeries != null)
                    netDownSeries.getData().remove(0);
                if (diskReadSeries != null)
                    diskReadSeries.getData().remove(0);
                if (diskWriteSeries != null)
                    diskWriteSeries.getData().remove(0);
                if (powerSeries != null)
                    powerSeries.getData().remove(0);
            }
        }

        timeSeconds++;

        // Background DB Logging (Requirement 6)
        // Store every 5 seconds or so?
        if (timeSeconds % 5 == 0) {
            database.MetricsDAO dao = new database.MetricsDAO();
            dao.insertMetrics(metrics);
        }
    }
}
