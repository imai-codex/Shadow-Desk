package monitoring.network;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;
import oshi.SystemInfo;
import oshi.hardware.NetworkIF;
import monitoring.SystemMetrics;

public class NetworkMonitor implements Runnable {
    private final SystemInfo systemInfo;
    private final SystemMetrics metrics;
    private boolean running;

    public NetworkMonitor() {
        this.systemInfo = new SystemInfo();
        this.metrics = SystemMetrics.getInstance();
        this.running = false;
    }

    @Override
    public void run() {
        running = true;
        List<NetworkIF> networkIFs = systemInfo.getHardware().getNetworkIFs();

        long prevRecv = 0;
        long prevSent = 0;

        // Initialize previous values
        for (NetworkIF net : networkIFs) {
            net.updateAttributes();
            prevRecv += net.getBytesRecv();
            prevSent += net.getBytesSent();
        }

        while (running) {
            try {
                Thread.sleep(1000);

                long currentRecv = 0;
                long currentSent = 0;

                // Refresh network interfaces list in case of changes (though heavy, so maybe
                // just iterate existing)
                // OSHI suggests refreshing attributes.
                // For simplicity/performance, let's stick to the initial list but update
                // attributes.
                // If user plugs in new adapter, might need refresh logic later.

                for (NetworkIF net : networkIFs) {
                    net.updateAttributes();
                    currentRecv += net.getBytesRecv();
                    currentSent += net.getBytesSent();
                }

                long dlSpeed = currentRecv - prevRecv;
                long ulSpeed = currentSent - prevSent;

                if (dlSpeed < 0)
                    dlSpeed = 0; // Handle rollover or reset
                if (ulSpeed < 0)
                    ulSpeed = 0;

                metrics.setDownloadSpeed(dlSpeed);
                metrics.setUploadSpeed(ulSpeed);

                prevRecv = currentRecv;
                prevSent = currentSent;

                // Signal Strength via netsh
                updateSignalStrength();

            } catch (InterruptedException e) {
                running = false;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void updateSignalStrength() {
        try {
            Process p = Runtime.getRuntime().exec("netsh wlan show interfaces");
            BufferedReader input = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line;
            while ((line = input.readLine()) != null) {
                if (line.trim().startsWith("Signal")) {
                    // Example: " Signal : 99%"
                    String[] parts = line.split(":");
                    if (parts.length > 1) {
                        String signalStr = parts[1].trim().replace("%", "");
                        try {
                            double signal = Double.parseDouble(signalStr);
                            metrics.setSignalStrength(signal);
                        } catch (NumberFormatException e) {
                            // Ignore
                        }
                    }
                    break;
                }
            }
            input.close();
        } catch (Exception e) {
            // Signal strength might not be available or command failed
            metrics.setSignalStrength(0);
        }
    }

    public void stop() {
        running = false;
    }
}
