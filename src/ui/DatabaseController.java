package ui;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import database.MetricsDAO;
import database.MetricsDAO.SystemMetricsData;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.io.File;
import java.io.PrintWriter;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class DatabaseController implements Initializable {

    @FXML
    private DatePicker startDatePicker;
    @FXML
    private DatePicker endDatePicker;
    @FXML
    private TableView<SystemMetricsData> metricsTable;
    @FXML
    private TableColumn<SystemMetricsData, String> timeColumn;
    @FXML
    private TableColumn<SystemMetricsData, Double> cpuColumn;
    @FXML
    private TableColumn<SystemMetricsData, String> memUsedColumn;
    @FXML
    private TableColumn<SystemMetricsData, Double> netUpColumn;
    @FXML
    private TableColumn<SystemMetricsData, Double> netDownColumn;
    @FXML
    private TableColumn<SystemMetricsData, Double> gpuColumn;

    private MetricsDAO metricsDAO;
    private final ObservableList<SystemMetricsData> metricsData = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        metricsDAO = new MetricsDAO();

        timeColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        cpuColumn.setCellValueFactory(new PropertyValueFactory<>("cpuLoad"));
        memUsedColumn.setCellValueFactory(new PropertyValueFactory<>("usedMemory")); // Uses getter which formulates
                                                                                     // string? No, used Long in DAO but
                                                                                     // formatted in getter.
        // Wait, DAO inner class has public long usedMemory but getters.
        // PropertyValueFactory uses getters if available.
        // MetricsDAO.SystemMetricsData has getUsedMemory() returning String. Correct.

        netUpColumn.setCellValueFactory(new PropertyValueFactory<>("uploadSpeed"));
        netDownColumn.setCellValueFactory(new PropertyValueFactory<>("downloadSpeed"));
        gpuColumn.setCellValueFactory(new PropertyValueFactory<>("gpuLoad"));

        metricsTable.setItems(metricsData);

        // Default to today
        startDatePicker.setValue(LocalDate.now());
        endDatePicker.setValue(LocalDate.now().plusDays(1));

        handleFilter();
    }

    @FXML
    private void handleFilter() {
        if (startDatePicker.getValue() != null && endDatePicker.getValue() != null) {
            String start = startDatePicker.getValue().atStartOfDay().toString();
            String end = endDatePicker.getValue().atTime(23, 59, 59).toString();

            List<SystemMetricsData> data = metricsDAO.getMetricsByDate(start, end);
            metricsData.setAll(data);
        }
    }

    @FXML
    private void handleExport() {
        if (metricsData.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Data");
            alert.setHeaderText(null);
            alert.setContentText("There is no data to export.");
            alert.showAndWait();
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Metrics Data");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        fileChooser.setInitialFileName("metrics_export_" + System.currentTimeMillis() + ".csv");

        // Get the stage from any node in the scene
        if (metricsTable.getScene() == null || metricsTable.getScene().getWindow() == null) {
            return; // Should not happen if triggered by button in the scene
        }

        Stage stage = (Stage) metricsTable.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try (PrintWriter pw = new PrintWriter(file)) {
                pw.println("Timestamp,CPU,GPU,NetUp,NetDown,MemUsed");
                for (SystemMetricsData d : metricsData) {
                    pw.printf("%s,%.2f,%.2f,%.2f,%.2f,%s%n",
                            d.getTimestamp(), d.getCpuLoad(), d.getGpuLoad(),
                            d.getUploadSpeed(), d.getDownloadSpeed(), d.getUsedMemory());
                }

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Export Successful");
                alert.setHeaderText(null);
                alert.setContentText("Data exported successfully to " + file.getAbsolutePath());
                alert.showAndWait();
            } catch (Exception e) {
                e.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Export Failed");
                alert.setHeaderText(null);
                alert.setContentText("Could not save the file: " + e.getMessage());
                alert.showAndWait();
            }
        }
    }

    @FXML
    private void handleClear() {
        metricsDAO.clearMetrics();
        metricsData.clear();
    }
}
