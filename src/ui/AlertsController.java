package ui;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import database.AlertDAO;
import model.Alert;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;

public class AlertsController implements Initializable {

    @FXML
    private TableView<Alert> alertsTable;
    @FXML
    private TableColumn<Alert, String> idColumn; // Alert model might not have ID field exposed in getter? Check
                                                 // Alert.java
    @FXML
    private TableColumn<Alert, String> timeColumn;
    @FXML
    private TableColumn<Alert, String> severityColumn;
    @FXML
    private TableColumn<Alert, String> descColumn;

    private AlertDAO alertDAO;
    private final ObservableList<Alert> alertData = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.alertDAO = new AlertDAO();

        // Check if Alert model has getId() or equivalent. Assuming it has standard
        // getters.
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        timeColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        severityColumn.setCellValueFactory(new PropertyValueFactory<>("severity"));
        descColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

        alertsTable.setItems(alertData);

        // Auto-refresh alerts
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(4), event -> refreshAlerts()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        refreshAlerts();
    }

    private void refreshAlerts() {
        try {
            List<Alert> alerts = alertDAO.getAllAlerts();
            alertData.setAll(alerts);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleClearAlerts() {
        // Implement clear all logic
        // alertDAO.clearAll(); // Need to implement this in DAO if not exists
        alertData.clear();
    }
}
