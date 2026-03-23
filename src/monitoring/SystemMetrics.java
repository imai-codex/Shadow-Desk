package monitoring;

public class SystemMetrics {
    private static SystemMetrics instance;

    // CPU
    private double cpuLoad;

    // Memory
    private long totalMemory;
    private long usedMemory;

    // Network
    private double uploadSpeed; // bytes per second
    private double downloadSpeed; // bytes per second
    private double signalStrength; // 0-100 (estimated)

    // Disk
    private double diskUsagePercent;
    private long diskReadBytes;
    private long diskWriteBytes;
    private long totalDiskSpace;
    private long usedDiskSpace;

    // GPU (Estimated)
    private double gpuLoad;
    private double gpuTemperature;

    // Power
    private double powerUsage; // Estimated Watts
    private double batteryLevel; // 0.0 to 1.0

    private SystemMetrics() {
    }

    public static synchronized SystemMetrics getInstance() {
        if (instance == null) {
            instance = new SystemMetrics();
        }
        return instance;
    }

    // Getters and Setters with synchronization
    public synchronized double getCpuLoad() {
        return cpuLoad;
    }

    public synchronized void setCpuLoad(double cpuLoad) {
        this.cpuLoad = cpuLoad;
    }

    public synchronized long getTotalMemory() {
        return totalMemory;
    }

    public synchronized void setTotalMemory(long totalMemory) {
        this.totalMemory = totalMemory;
    }

    public synchronized long getUsedMemory() {
        return usedMemory;
    }

    public synchronized void setUsedMemory(long usedMemory) {
        this.usedMemory = usedMemory;
    }

    public synchronized double getUploadSpeed() {
        return uploadSpeed;
    }

    public synchronized void setUploadSpeed(double uploadSpeed) {
        this.uploadSpeed = uploadSpeed;
    }

    public synchronized double getDownloadSpeed() {
        return downloadSpeed;
    }

    public synchronized void setDownloadSpeed(double downloadSpeed) {
        this.downloadSpeed = downloadSpeed;
    }

    public synchronized double getSignalStrength() {
        return signalStrength;
    }

    public synchronized void setSignalStrength(double signalStrength) {
        this.signalStrength = signalStrength;
    }

    public synchronized double getDiskUsagePercent() {
        return diskUsagePercent;
    }

    public synchronized void setDiskUsagePercent(double diskUsagePercent) {
        this.diskUsagePercent = diskUsagePercent;
    }

    public synchronized long getDiskReadBytes() {
        return diskReadBytes;
    }

    public synchronized void setDiskReadBytes(long diskReadBytes) {
        this.diskReadBytes = diskReadBytes;
    }

    public synchronized long getDiskWriteBytes() {
        return diskWriteBytes;
    }

    public synchronized void setDiskWriteBytes(long diskWriteBytes) {
        this.diskWriteBytes = diskWriteBytes;
    }

    public synchronized long getTotalDiskSpace() {
        return totalDiskSpace;
    }

    public synchronized void setTotalDiskSpace(long totalDiskSpace) {
        this.totalDiskSpace = totalDiskSpace;
    }

    public synchronized long getUsedDiskSpace() {
        return usedDiskSpace;
    }

    public synchronized void setUsedDiskSpace(long usedDiskSpace) {
        this.usedDiskSpace = usedDiskSpace;
    }

    public synchronized double getGpuLoad() {
        return gpuLoad;
    }

    public synchronized void setGpuLoad(double gpuLoad) {
        this.gpuLoad = gpuLoad;
    }

    public synchronized double getGpuTemperature() {
        return gpuTemperature;
    }

    public synchronized void setGpuTemperature(double gpuTemperature) {
        this.gpuTemperature = gpuTemperature;
    }

    public synchronized double getPowerUsage() {
        return powerUsage;
    }

    public synchronized void setPowerUsage(double powerUsage) {
        this.powerUsage = powerUsage;
    }

    public synchronized double getBatteryLevel() {
        return batteryLevel;
    }

    public synchronized void setBatteryLevel(double batteryLevel) {
        this.batteryLevel = batteryLevel;
    }
}
