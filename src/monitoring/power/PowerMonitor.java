package monitoring.power;

import java.util.List;
import oshi.SystemInfo;
import oshi.hardware.PowerSource;
import monitoring.SystemMetrics;

public class PowerMonitor implements Runnable {
    private final SystemInfo systemInfo;
    private final SystemMetrics metrics;
    private boolean running;

    public PowerMonitor() {
        this.systemInfo = new SystemInfo();
        this.metrics = SystemMetrics.getInstance();
        this.running = false;
    }

    @Override
    public void run() {
        running = true;
        List<PowerSource> powerSources = systemInfo.getHardware().getPowerSources();

        while (running) {
            try {
                Thread.sleep(2000); // Power doesn't change that fast usually

                double batteryLevel = 0.0;
                boolean hasBattery = false;

                // Re-fetch power sources? Or update?
                powerSources = systemInfo.getHardware().getPowerSources();
                if (!powerSources.isEmpty()) {
                    for (PowerSource ps : powerSources) {
                        ps.updateAttributes(); // OSHI 6.x
                        batteryLevel = ps.getRemainingCapacityPercent();
                        hasBattery = true; // Assume at least one valid battery
                    }
                }

                metrics.setBatteryLevel(batteryLevel);

                // Estimate Power Usage based on CPU Load and hypothetical Max Power
                // Total Power ~= Base + (CPU_Load% * Max_CPU_Power) + (GPU_Load% *
                // Max_GPU_Power)
                // Let's assume a standard profile.
                double basePower = hasBattery ? 10.0 : 30.0; // W
                double maxCpuPower = hasBattery ? 35.0 : 95.0; // W
                double maxGpuPower = hasBattery ? 50.0 : 150.0; // W

                double cpuLoad = metrics.getCpuLoad();
                double gpuLoad = metrics.getGpuLoad();

                double estimatedPower = basePower + (cpuLoad / 100.0 * maxCpuPower) + (gpuLoad / 100.0 * maxGpuPower);

                metrics.setPowerUsage(Math.round(estimatedPower * 10.0) / 10.0);

            } catch (InterruptedException e) {
                running = false;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void stop() {
        running = false;
    }
}
