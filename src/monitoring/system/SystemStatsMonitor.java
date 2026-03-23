package monitoring.system;

import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;
import monitoring.SystemMetrics;

public class SystemStatsMonitor implements Runnable {
    private final SystemInfo systemInfo;
    private final HardwareAbstractionLayer hardware;
    private final SystemMetrics metrics;
    private boolean running;

    public SystemStatsMonitor() {
        this.systemInfo = new SystemInfo();
        this.hardware = systemInfo.getHardware();
        this.metrics = SystemMetrics.getInstance();
        this.running = false;
    }

    @Override
    public void run() {
        running = true;
        CentralProcessor processor = hardware.getProcessor();
        GlobalMemory memory = hardware.getMemory();

        long[] prevTicks = processor.getSystemCpuLoadTicks();

        while (running) {
            try {
                // CPU Wait for a second to get accurate load
                Thread.sleep(1000);
                long[] ticks = processor.getSystemCpuLoadTicks();
                double cpuLoad = processor.getSystemCpuLoadBetweenTicks(prevTicks) * 100.0;
                prevTicks = ticks;

                metrics.setCpuLoad(cpuLoad);

                // Memory
                metrics.setTotalMemory(memory.getTotal());
                metrics.setUsedMemory(memory.getTotal() - memory.getAvailable());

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
