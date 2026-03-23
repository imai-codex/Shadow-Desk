package detection;

import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

public class AnomalyDetector {

    private static final Set<String> SUSPICIOUS_PROCESSES = new HashSet<>(Arrays.asList(
            "keylogger.exe", "ncat.exe", "netcat.exe", "wireshark.exe", "powershell.exe", "cmd.exe"));

    private Set<String> baselineProcesses;

    public AnomalyDetector() {
        this.baselineProcesses = new HashSet<>();
    }

    public void setBaseline(List<String> processes) {
        // Extract process names from the raw lines (simplified)
        for (String raw : processes) {
            String name = extractProcessName(raw);
            if (name != null)
                baselineProcesses.add(name);
        }
    }

    public boolean isBaselineSet() {
        return !baselineProcesses.isEmpty();
    }

    public String detectNewProcess(List<String> currentProcesses) {
        for (String raw : currentProcesses) {
            String name = extractProcessName(raw);
            if (name != null && !baselineProcesses.contains(name)) {
                return name; // Return the first new process found
            }
        }
        return null;
    }

    public String detectSuspiciousProcess(List<String> currentProcesses) {
        for (String raw : currentProcesses) {
            String name = extractProcessName(raw);
            if (name != null && SUSPICIOUS_PROCESSES.contains(name.toLowerCase())) {
                return name;
            }
        }
        return null;
    }

    private String extractProcessName(String rawLine) {
        // Tasklist format: "Image Name PID Session Name Session# Mem Usage"
        // Simple extraction: take the first token
        if (rawLine == null || rawLine.isEmpty())
            return null;
        String[] tokens = rawLine.trim().split("\\s+");
        if (tokens.length > 0)
            return tokens[0];
        return null;
    }
}
