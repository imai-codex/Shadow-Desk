package monitoring;

import java.lang.management.ManagementFactory;
import com.sun.management.OperatingSystemMXBean;

public class ResourceMonitor {

    private OperatingSystemMXBean osBean;

    public ResourceMonitor() {
        try {
            osBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        } catch (Exception e) {
            System.err.println("Failed to initialize OperatingSystemMXBean: " + e.getMessage());
        }
    }

    public double getCpuUsage() {
        if (osBean != null) {
            // Returns a value between 0.0 and 1.0.
            // First call might return NaN or 0.
            double load = osBean.getCpuLoad();
            return load < 0 ? 0 : load * 100;
        }
        return 0.0;
    }

    public long getTotalMemory() {
        if (osBean != null) {
            return osBean.getTotalMemorySize();
        }
        return 0;
    }

    public long getFreeMemory() {
        if (osBean != null) {
            return osBean.getFreeMemorySize();
        }
        return 0;
    }

    public long getUsedMemory() {
        return getTotalMemory() - getFreeMemory();
    }

    public double getUsedMemoryGB() {
        long used = getUsedMemory();
        return used / (1024.0 * 1024.0 * 1024.0);
    }
}
