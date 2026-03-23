package monitoring;

import database.AlertDAO;
import model.Alert;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ProcessMonitor implements Runnable {
    private boolean running = false;
    private AlertDAO alertDAO;

    public ProcessMonitor() {
        this.alertDAO = new AlertDAO();
    }

    private detection.AnomalyDetector detector;

    @Override
    public void run() {
        running = true;
        detector = new detection.AnomalyDetector();
        System.out.println("Process Monitor started.");

        while (running) {
            try {
                List<String> processes = getRunningProcesses();

                // 1. Establish Baseline on First Run
                if (!detector.isBaselineSet()) {
                    detector.setBaseline(processes);
                    System.out.println("Baseline established with " + processes.size() + " processes.");
                } else {
                    String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

                    // 2. Check for Suspicious Processes (Blacklist)
                    String suspicious = detector.detectSuspiciousProcess(processes);
                    if (suspicious != null) {
                        createAlert(timestamp, "HIGH", "Suspicious Monitor: " + suspicious);
                    }

                    // 3. Check for Anomalous/New Processes (Behavioral)
                    String newProcess = detector.detectNewProcess(processes);
                    if (newProcess != null) {
                        createAlert(timestamp, "MEDIUM", "New Process Detected: " + newProcess);
                        // Add to baseline to avoid spamming alerts for the same new process
                        // detecting.updateBaseline(newProcess); // Simplified for this demo
                    }
                }

                Thread.sleep(5000); // Check every 5 seconds
            } catch (InterruptedException e) {
                running = false;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void createAlert(String timestamp, String severity, String description) {
        Alert alert = new Alert(timestamp, severity, description);
        try {
            alertDAO.insertAlert(alert);
            System.out.println("ALERT [" + severity + "]: " + description);
        } catch (Exception e) {
            System.err.println("Failed to log alert: " + e.getMessage());
        }
    }

    private List<String> getRunningProcesses() throws Exception {
        List<String> processList = new ArrayList<>();
        String line;
        Process p = Runtime.getRuntime().exec(System.getenv("windir") + "\\system32\\" + "tasklist.exe");
        BufferedReader input = new BufferedReader(new InputStreamReader(p.getInputStream()));
        while ((line = input.readLine()) != null) {
            // Basic filtering to skip headers
            if (line.contains("Image Name") || line.contains("===") || line.trim().isEmpty())
                continue;
            processList.add(line);
        }
        input.close();
        return processList;
    }

    public void stop() {
        running = false;
    }
}
