package monitoring.advanced;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import monitoring.ResourceMonitor;

public class HardwareMonitor {

    private ResourceMonitor cpuMonitor;

    public HardwareMonitor() {
        this.cpuMonitor = new ResourceMonitor();
    }

    public Map<String, String> getDiskUsage() {
        Map<String, String> disks = new HashMap<>();
        File[] roots = File.listRoots();
        for (File root : roots) {
            long total = root.getTotalSpace();
            long free = root.getFreeSpace();
            long used = total - free;

            double usedGb = used / (1024.0 * 1024 * 1024);
            double totalGb = total / (1024.0 * 1024 * 1024);

            disks.put(root.getAbsolutePath(), String.format("Used: %.2f GB / %.2f GB", usedGb, totalGb));
        }
        return disks;
    }

    /**
     * Estimates GPU Load based on CPU load and "gaming" heuristics.
     * ACADEMIC NOTE: Java cannot access GPU directly without native libraries like
     * JNA/JNI/Oshi.
     * This is a simulated metric for demonstration purposes.
     */
    public double getEstimatedGpuLoad() {
        double cpuLoad = cpuMonitor.getCpuUsage();
        // Simulation: GPU often mirrors CPU in general desktop use, but spikes
        // differently.
        // We add a random variance to simulate asynchronous load.
        double variance = (Math.random() * 20) - 10;
        double gpu = cpuLoad + variance;
        return Math.max(0, Math.min(100, gpu));
    }

    /**
     * Estimated Thermal State
     */
    public String getThermalState() {
        double load = cpuMonitor.getCpuUsage();
        if (load > 80)
            return "CRITICAL (>80°C)";
        if (load > 50)
            return "WARM (50-80°C)";
        return "NORMAL (<50°C)";
    }
}
