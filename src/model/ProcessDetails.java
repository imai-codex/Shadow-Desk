package model;

public class ProcessDetails {
    private String name;
    private String pid;
    private String sessionName;
    private String status;
    private String memoryUsage; // formatted string
    private long memoryBytes;
    private double cpuUsage; // Estimated or fetched
    private boolean isBackground;
    private String user;
    private String state;

    public ProcessDetails(String name, String pid, String sessionName, String memoryUsage) {
        this.name = name;
        this.pid = pid;
        this.sessionName = sessionName;
        this.memoryUsage = memoryUsage;
        this.isBackground = determineIfBackground(sessionName);
        this.cpuUsage = 0.0;
        parseMemoryBytes(memoryUsage);
    }

    public ProcessDetails(String name, String pid, String user, String state, double cpuUsage, long memoryBytes) {
        this.name = name;
        this.pid = pid;
        this.user = user;
        this.state = state;
        this.cpuUsage = cpuUsage;
        this.memoryBytes = memoryBytes;
        this.memoryUsage = String.format("%.2f MB", memoryBytes / 1024.0 / 1024.0);
        this.isBackground = false; // Default
    }

    private boolean determineIfBackground(String session) {
        return session != null && (session.toLowerCase().contains("services") || session.equals("0"));
    }

    private void parseMemoryBytes(String mem) {
        try {
            // format ex: "12,345 K"
            String clean = mem.replace(",", "").replace(" K", "").trim();
            this.memoryBytes = Long.parseLong(clean) * 1024;
        } catch (Exception e) {
            this.memoryBytes = 0;
        }
    }

    public String getName() {
        return name;
    }

    public String getPid() {
        return pid;
    }

    public String getSessionName() {
        return sessionName;
    }

    public String getMemoryUsage() {
        return memoryUsage;
    }

    public long getMemoryBytes() {
        return memoryBytes;
    }

    public double getCpuUsage() {
        return cpuUsage;
    }

    public void setCpuUsage(double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }

    public boolean isBackground() {
        return isBackground;
    }

    public String getStatus() {
        return status;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }
}
