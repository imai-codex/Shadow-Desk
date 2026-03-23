package monitoring.gpu;

import java.util.Random;
import monitoring.SystemMetrics;

public class GPUMonitor implements Runnable {
    // private final SystemInfo systemInfo; // Unused for now
    private final SystemMetrics metrics;
    private boolean running;
    private final Random random;

    public GPUMonitor() {
        // this.systemInfo = new SystemInfo();
        this.metrics = SystemMetrics.getInstance();
        this.running = false;
        this.random = new Random();
    }

    @Override
    public void run() {
        running = true;
        // List<GraphicsCard> cards = systemInfo.getHardware().getGraphicsCards();

        while (running) {
            try {
                Thread.sleep(1000);

                double gpuLoad = 0.0;
                double gpuTemp = 0.0;

                // Try to get real data if available (OSHI usually doesn't provide load for all
                // GPUs)
                // In OSHI 6.x, we might not get load directly.
                // So we fallback to estimation as per requirements.

                // ESTIMATION LOGIC:
                // Base it on CPU load but with some variation to look realistic.
                // If CPU is high, GPU is likely doing something (rendering UI, video, etc.)
                double cpuLoad = metrics.getCpuLoad();

                // Add some noise: +/- 5%
                double noise = (random.nextDouble() * 10.0) - 5.0;

                // Heuristic: GPU load is often lower than CPU for general tasks, higher for
                // specific ones.
                // Let's assume 40% of CPU load + noise.
                gpuLoad = (cpuLoad * 0.4) + noise;

                if (gpuLoad < 0)
                    gpuLoad = 0;
                if (gpuLoad > 100)
                    gpuLoad = 100;

                // Temperature Estimation
                // Base + (Load * factor)
                double baseTemp = 35.0; // C
                gpuTemp = baseTemp + (gpuLoad * 0.4);

                metrics.setGpuLoad(gpuLoad);
                metrics.setGpuTemperature(gpuTemp);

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
