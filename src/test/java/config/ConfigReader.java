package config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads test configuration from {@code config.properties} with JVM system property overrides.
 */
public final class ConfigReader {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                PROPERTIES.load(input);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load config.properties from classpath", e);
        }
    }

    private ConfigReader() {
    }

    public static String getBaseUrl() {
        return getString("base.url", "baseUrl", "https://www.saucedemo.com/");
    }

    public static String getBrowser() {
        return getString("browser", "browser", "chromium").toLowerCase();
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(getString("headless", "headless", "true"));
    }

    public static double getSlowMo() {
        double slowMo = parseNonNegativeDouble("slow.mo", "slowMo", "0");
        return slowMo;
    }

    public static double getTimeoutMs() {
        double timeoutMs = parseNonNegativeDouble("timeout.ms", "timeoutMs", "30000");
        if (timeoutMs <= 0) {
            throw new IllegalArgumentException("timeoutMs must be greater than 0, got: " + timeoutMs);
        }
        return timeoutMs;
    }

    private static double parseNonNegativeDouble(String propertyKey, String altSystemKey, String defaultValue) {
        String raw = getString(propertyKey, altSystemKey, defaultValue);
        try {
            double value = Double.parseDouble(raw);
            if (value < 0) {
                throw new IllegalArgumentException(altSystemKey + " cannot be negative, got: " + raw);
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid numeric value for " + altSystemKey + ": '" + raw + "'", e);
        }
    }

    public static boolean isScreenshotOnFailure() {
        return Boolean.parseBoolean(getString("screenshot.on.failure", "screenshotOnFailure", "true"));
    }

    private static String getString(String propertyKey, String altSystemKey, String defaultValue) {
        String sysValue = System.getProperty(propertyKey);
        if (isPresent(sysValue)) {
            return sysValue.trim();
        }
        String altSysValue = System.getProperty(altSystemKey);
        if (isPresent(altSysValue)) {
            return altSysValue.trim();
        }
        String fileValue = PROPERTIES.getProperty(propertyKey);
        if (isPresent(fileValue)) {
            return fileValue.trim();
        }
        return defaultValue;
    }

    private static boolean isPresent(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
