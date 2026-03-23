package model;

public class Alert {
    private int id;
    private String timestamp;
    private String severity; // HIGH, MEDIUM, LOW
    private String description;

    public Alert(String timestamp, String severity, String description) {
        this.timestamp = timestamp;
        this.severity = severity;
        this.description = description;
    }

    public Alert(int id, String timestamp, String severity, String description) {
        this.id = id;
        this.timestamp = timestamp;
        this.severity = severity;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getSeverity() {
        return severity;
    }

    public String getDescription() {
        return description;
    }
}
