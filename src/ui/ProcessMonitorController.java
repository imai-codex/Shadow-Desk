package ui;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import model.ProcessDetails;
import monitoring.advanced.AdvancedProcessList;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.List;

public class ProcessMonitorController implements Initializable {

    @FXML
    private TableView<ProcessDetails> processTable;
    @FXML
    private TableColumn<ProcessDetails, String> pidColumn;
    @FXML
    private TableColumn<ProcessDetails, String> nameColumn;
    @FXML
    private TableColumn<ProcessDetails, String> userColumn;
    @FXML
    private TableColumn<ProcessDetails, Double> cpuColumn;
    @FXML
    private TableColumn<ProcessDetails, String> memColumn;
    @FXML
    private TableColumn<ProcessDetails, String> stateColumn;

    private AdvancedProcessList processListService;
    private final ObservableList<ProcessDetails> processData = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        processListService = new AdvancedProcessList();

        pidColumn.setCellValueFactory(new PropertyValueFactory<>("pid"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        userColumn.setCellValueFactory(new PropertyValueFactory<>("user"));
        cpuColumn.setCellValueFactory(new PropertyValueFactory<>("cpuUsage"));
        memColumn.setCellValueFactory(new PropertyValueFactory<>("memoryUsage"));
        stateColumn.setCellValueFactory(new PropertyValueFactory<>("state"));

        // Custom cell factory for CPU to format decimal
        cpuColumn.setCellFactory(column -> new javafx.scene.control.TableCell<ProcessDetails, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.1f%%", item));
                }
            }
        });

        processTable.setItems(processData);

        startRefreshLoop();
    }

    private void startRefreshLoop() {
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(3), event -> refreshProcesses()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void refreshProcesses() {
        // Run in background if possible, but OSHI is fast enough for small intervals
        // For smoother UI, maybe Task? But keeping it simple as requested.
        try {
            List<ProcessDetails> currentList = processListService.getProcessList();

            // Basic optimization: update existing items or clear and add all
            // For now, clear and add all to be safe, though specific updates are better
            processData.clear();
            processData.addAll(currentList);

            // Sort by CPU usage descending by default
            processTable.getSortOrder().add(cpuColumn);
            cpuColumn.setSortType(TableColumn.SortType.DESCENDING);
            processTable.sort();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
