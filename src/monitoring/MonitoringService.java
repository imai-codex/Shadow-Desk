package monitoring;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import monitoring.disk.DiskMonitor;
import monitoring.gpu.GPUMonitor;
import monitoring.network.NetworkMonitor;
import monitoring.power.PowerMonitor;
import monitoring.system.SystemStatsMonitor;

public class MonitoringService {
    private ExecutorService executor;
    private SystemStatsMonitor systemMonitor;
    private NetworkMonitor networkMonitor;
    private DiskMonitor diskMonitor;
    private PowerMonitor powerMonitor;
    private GPUMonitor gpuMonitor;
    private monitoring.ProcessMonitor processMonitor; // Added field
    private Runnable dataLogger;

    public MonitoringService() {
        executor = Executors.newFixedThreadPool(7);
        systemMonitor = new SystemStatsMonitor();
        networkMonitor = new NetworkMonitor();
        diskMonitor = new DiskMonitor();
        powerMonitor = new PowerMonitor();
        gpuMonitor = new GPUMonitor();
        processMonitor = new monitoring.ProcessMonitor();

        dataLogger = () -> {
            database.MetricsDAO metricsDAO = new database.MetricsDAO();
            database.AlertDAO alertDAO = new database.AlertDAO();

            while (!Thread.currentThread().isInterrupted()) {
                try {
                    int interval = utils.Config.getInt("refreshRate");
                    if (interval < 1)
                        interval = 5;
                    Thread.sleep(interval * 1000L);

                    SystemMetrics metrics = SystemMetrics.getInstance();

                    // Log metrics if enabled
                    if (utils.Config.getBoolean("dbLogEnabled")) {
                        metricsDAO.insertMetrics(metrics);
                    }

                    // Check Thresholds
                    double cpuLimit = utils.Config.getDouble("cpuThreshold");
                    if (metrics.getCpuLoad() > cpuLimit) {
                        alertDAO.insertAlert(new model.Alert(
                                java.time.LocalDateTime.now().toString(),
                                "HIGH",
                                "CPU Usage Exceeded: " + metrics.getCpuLoad() + "% > " + cpuLimit + "%"));
                    }

                    double memLimitGB = utils.Config.getDouble("memThreshold");
                    double usedMemGB = metrics.getUsedMemory() / 1024.0 / 1024.0 / 1024.0;
                    if (usedMemGB > memLimitGB) {
                        alertDAO.insertAlert(new model.Alert(
                                java.time.LocalDateTime.now().toString(),
                                "MEDIUM",
                                "Memory Usage High: " + String.format("%.2f", usedMemGB) + "GB > " + memLimitGB
                                        + "GB"));
                    }

                    double diskLimit = utils.Config.getDouble("diskThreshold");
                    if (metrics.getDiskUsagePercent() > diskLimit) {
                        alertDAO.insertAlert(new model.Alert(
                                java.time.LocalDateTime.now().toString(),
                                "HIGH",
                                "Disk Usage High: " + String.format("%.1f", metrics.getDiskUsagePercent()) + "%"));
                    }

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
    }

    public void start() {
        executor.submit(systemMonitor);
        executor.submit(networkMonitor);
        executor.submit(diskMonitor);
        executor.submit(powerMonitor);
        executor.submit(gpuMonitor);
        executor.submit(processMonitor); // Submitted new monitor
        executor.submit(dataLogger);
    }

    public void stop() {
        if (systemMonitor != null)
            systemMonitor.stop();
        if (networkMonitor != null)
            networkMonitor.stop();
        if (diskMonitor != null)
            diskMonitor.stop();
        if (powerMonitor != null)
            powerMonitor.stop();
        if (gpuMonitor != null)
            gpuMonitor.stop();
        if (processMonitor != null) // Added stop for new monitor
            processMonitor.stop();
        executor.shutdownNow();
    }
}
