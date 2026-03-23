package application;

import javafx.application.Application;
import javafx.application.Platform;
import java.net.URL;
import javafx.stage.Stage;
import javafx.scene.Scene;

import javafx.fxml.FXMLLoader;

public class Main extends Application {

    private monitoring.MonitoringService monitoringService;

    @Override
    public void start(Stage primaryStage) {
        try {
            System.out.println("Initializing UI...");
            // Load the Dashboard FXML directly (Login removed)
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Dashboard.fxml"));
            javafx.scene.Parent root = loader.load();

            Scene scene = new Scene(root, 1280, 800);

            // Check if CSS exists before adding
            URL cssResource = getClass().getResource("/css/application.css");
            if (cssResource != null) {
                scene.getStylesheets().add(cssResource.toExternalForm());
            } else {
                System.err.println("CSS file not found: /css/application.css");
            }

            primaryStage.setScene(scene);
            primaryStage.setTitle("ShadowDesk - Intelligent Activity Monitor");
            primaryStage.show();
            System.out.println("UI Shown successfully.");

            // Start Background Monitoring Service
            try {
                System.out.println("Starting Monitoring Service...");
                monitoringService = new monitoring.MonitoringService();
                monitoringService.start();
                System.out.println("Monitoring Service started.");
            } catch (Exception e) {
                System.err.println("Failed to start monitoring service:");
                e.printStackTrace();
                // Consider showing an Alert dialog here to inform the user
            }

            primaryStage.setOnCloseRequest(e -> {
                stop();
                Platform.exit();
                System.exit(0);
            });

        } catch (Exception e) {
            System.err.println("Failed to start application:");
            e.printStackTrace();
        }
    }

    @Override
    public void stop() {
        if (monitoringService != null) {
            monitoringService.stop();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
