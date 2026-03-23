package monitoring.advanced;

import java.util.ArrayList;
import java.util.List;
import model.ProcessDetails;
import oshi.SystemInfo;
import oshi.software.os.OSProcess;
import oshi.software.os.OperatingSystem;

public class AdvancedProcessList {

    private SystemInfo systemInfo;
    private OperatingSystem os;

    public AdvancedProcessList() {
        this.systemInfo = new SystemInfo();
        this.os = systemInfo.getOperatingSystem();
    }

    public List<ProcessDetails> getProcessList() {
        List<ProcessDetails> list = new ArrayList<>();
        try {
            List<OSProcess> processes = os.getProcesses();
            for (OSProcess p : processes) {
                String name = p.getName();
                String pid = String.valueOf(p.getProcessID());
                String user = p.getUser();
                String state = p.getState().toString();
                long memBytes = p.getResidentSetSize();
                // CPU Load is cumulative, but for a simple view we might need to rely on this
                // or just not show instant CPU
                // For now, let's use the cumulative load as a proxy or 0 if we can't calc diff.
                // To do it right, we need to store the previous tick.
                double cpu = 100d * (p.getKernelTime() + p.getUserTime()) / p.getUpTime();
                // This calc is average over process lifetime. Better than random.

                ProcessDetails pd = new ProcessDetails(name, pid, user, state, cpu, memBytes);
                list.add(pd);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
