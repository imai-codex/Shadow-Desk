package utils;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class Config {
    private static final String CONFIG_FILE = "config.properties";
    private static Properties properties = new Properties();

    static {
        load();
    }

    public static void load() {
        try (FileInputStream in = new FileInputStream(CONFIG_FILE)) {
            properties.load(in);
        } catch (IOException e) {
            // Default settings if file not found
            properties.setProperty("cpuThreshold", "90.0");
            properties.setProperty("memThreshold", "8.0"); // GB
            properties.setProperty("diskThreshold", "95.0");
            properties.setProperty("refreshRate", "2");
            properties.setProperty("procMonEnabled", "true");
            properties.setProperty("netMonEnabled", "true");
            properties.setProperty("dbLogEnabled", "true");
        }
    }

    public static void save() {
        try (FileOutputStream out = new FileOutputStream(CONFIG_FILE)) {
            properties.store(out, "ShadowDesk Configuration");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String get(String key) {
        return properties.getProperty(key);
    }

    public static void set(String key, String value) {
        properties.setProperty(key, value);
    }

    public static double getDouble(String key) {
        try {
            return Double.parseDouble(properties.getProperty(key));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(properties.getProperty(key));
    }

    public static int getInt(String key) {
        try {
            return Integer.parseInt(properties.getProperty(key));
        } catch (Exception e) {
            return 1;
        }
    }
}
