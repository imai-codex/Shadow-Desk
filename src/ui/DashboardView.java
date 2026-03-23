package ui;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import database.AlertDAO;
import model.Alert;

import java.util.List;

public class DashboardView {

    @FXML
    private ListView<String> alertListView;

    @FXML
    private javafx.scene.control.Label cpuLabel;
    @FXML
    private javafx.scene.control.Label memoryLabel;
    @FXML
    private javafx.scene.layout.BorderPane mainLayout;

    private AlertDAO alertDAO;
    private monitoring.ResourceMonitor resourceMonitor;
    private javafx.scene.Node dashboardContent;

    public void initialize() {
        alertDAO = new AlertDAO();
        resourceMonitor = new monitoring.ResourceMonitor();

        if (mainLayout != null) {
            dashboardContent = mainLayout.getCenter();
        }

        refreshAlerts();
        startResourceLoop();
    }

    @FXML
    private void showMainDashboard() {
        if (dashboardContent != null && mainLayout != null) {
            mainLayout.setCenter(dashboardContent);
        }
    }

    private void startResourceLoop() {
        javafx.animation.Timeline timeline = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(javafx.util.Duration.seconds(2), event -> {
                    double cpu = resourceMonitor.getCpuUsage();
                    double ram = resourceMonitor.getUsedMemoryGB();

                    if (cpuLabel != null) {
                        cpuLabel.setText(String.format("%.1f%%", cpu));
                    }
                    if (memoryLabel != null) {
                        memoryLabel.setText(String.format("%.2f GB", ram));
                    }
                }));
        timeline.setCycleCount(javafx.animation.Animation.INDEFINITE);
        timeline.play();
    }

    private void refreshAlerts() {
        if (alertListView != null) {
            List<Alert> alerts = alertDAO.getAllAlerts();
            ObservableList<String> items = FXCollections.observableArrayList();
            for (Alert a : alerts) {
                items.add(String.format("[%s] %s: %s", a.getTimestamp(), a.getSeverity(), a.getDescription()));
            }
            alertListView.setItems(items);
        }
    }

    @FXML
    private void handleRefresh() {
        refreshAlerts();
    }
}
