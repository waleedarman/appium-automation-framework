package utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Reads framework configuration from the classpath, with system-property overrides. */
public final class ConfigReader {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = loadProperties();

    private ConfigReader() {
    }

    public static String getString(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Configuration property key must not be null or blank.");
        }

        String value = System.getProperty(key);
        if (value == null) {
            value = PROPERTIES.getProperty(key);
        }

        if (value == null) {
            throw new IllegalArgumentException("Missing required configuration property: " + key);
        }

        value = value.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Configuration property must not be empty: " + key);
        }
        return value;
    }

    public static int getInt(String key) {
        String value = getString(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Configuration property must be a valid integer: " + key + " (value: '" + value + "')",
                    exception);
        }
    }

    public static boolean getBoolean(String key) {
        String value = getString(key);
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        throw new IllegalArgumentException(
                "Configuration property must be 'true' or 'false': " + key + " (value: '" + value + "')");
    }

    private static Properties loadProperties() {
        InputStream resource = ConfigReader.class.getClassLoader().getResourceAsStream(CONFIG_FILE);
        if (resource == null) {
            throw new IllegalStateException("Required classpath configuration file not found: " + CONFIG_FILE);
        }

        Properties properties = new Properties();
        try (InputStream input = resource) {
            properties.load(input);
        } catch (IOException | IllegalArgumentException exception) {
            throw new IllegalStateException("Unable to load classpath configuration file: " + CONFIG_FILE, exception);
        }
        return properties;
    }
}
