package monitoring.disk;

import java.util.List;
import oshi.SystemInfo;
import oshi.hardware.HWDiskStore;
import oshi.software.os.OSFileStore;
import monitoring.SystemMetrics;

public class DiskMonitor implements Runnable {
    private final SystemInfo systemInfo;
    private final SystemMetrics metrics;
    private boolean running;

    public DiskMonitor() {
        this.systemInfo = new SystemInfo();
        this.metrics = SystemMetrics.getInstance();
        this.running = false;
    }

    @Override
    public void run() {
        running = true;
        List<HWDiskStore> disks = systemInfo.getHardware().getDiskStores();
        List<OSFileStore> fileStores = systemInfo.getOperatingSystem().getFileSystem().getFileStores();

        long prevRead = 0;
        long prevWrite = 0;

        // Initialize previous values
        for (HWDiskStore disk : disks) {
            prevRead += disk.getReadBytes();
            prevWrite += disk.getWriteBytes();
        }

        while (running) {
            try {
                Thread.sleep(1000);

                // Update Disk I/O
                // Refresh disk stores?
                // In OSHI 6.x, we re-fetch the list to get updated stats or use
                // updateAttributes if available.
                // HWDiskStore does NOT have updateAttributes in older versions, but usually
                // re-fetching is the way or
                // the existing objects might update if they are just wrappers.
                // OSHI documentation suggests re-calling getDiskStores() on hardware instance.
                disks = systemInfo.getHardware().getDiskStores();

                long currentRead = 0;
                long currentWrite = 0;

                for (HWDiskStore disk : disks) {
                    currentRead += disk.getReadBytes();
                    currentWrite += disk.getWriteBytes();
                }

                long readSpeed = currentRead - prevRead;
                long writeSpeed = currentWrite - prevWrite;

                // Handle rollover/reset
                if (readSpeed < 0)
                    readSpeed = 0;
                if (writeSpeed < 0)
                    writeSpeed = 0;

                metrics.setDiskReadBytes(readSpeed);
                metrics.setDiskWriteBytes(writeSpeed);

                prevRead = currentRead;
                prevWrite = currentWrite;

                // Update Storage Usage (Total / Used)
                // Re-fetch file stores
                fileStores = systemInfo.getOperatingSystem().getFileSystem().getFileStores();
                long totalSpace = 0;
                long usedSpace = 0;

                for (OSFileStore store : fileStores) {
                    totalSpace += store.getTotalSpace();
                    usedSpace += (store.getTotalSpace() - store.getUsableSpace());
                }

                metrics.setTotalDiskSpace(totalSpace);
                metrics.setUsedDiskSpace(usedSpace);

                if (totalSpace > 0) {
                    metrics.setDiskUsagePercent((double) usedSpace / totalSpace * 100.0);
                }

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
