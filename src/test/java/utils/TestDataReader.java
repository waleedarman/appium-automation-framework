package utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

/** Loads reusable test data from classpath property files. */
public final class TestDataReader {

    private static final String DEFAULT_RESOURCE_NAME = "login-test-data.properties";
    private static final Map<String, Properties> TEST_DATA_BY_RESOURCE = new ConcurrentHashMap<>();

    private TestDataReader() {
    }

    public static String getString(String key) {
        return getString(DEFAULT_RESOURCE_NAME, key);
    }

    public static String getString(String resourceName, String key) {
        if (resourceName == null || resourceName.isBlank()) {
            throw new IllegalArgumentException("Test data resource name must not be null or blank.");
        }
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Test data property key must not be null or blank.");
        }

        Properties testData = TEST_DATA_BY_RESOURCE.computeIfAbsent(resourceName, TestDataReader::loadTestData);
        String value = testData.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException(
                    "Missing test data property '" + key + "' in classpath resource '" + resourceName + "'.");
        }
        return value;
    }

    public static int getInt(String resourceName, String key) {
        String value = getString(resourceName, key).trim();
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Test data property '" + key + "' in '" + resourceName
                            + "' must be a valid integer, but was '" + value + "'.",
                    exception);
        }
    }

    private static Properties loadTestData(String resourceName) {
        InputStream resource = TestDataReader.class.getClassLoader().getResourceAsStream(resourceName);
        if (resource == null) {
            throw new IllegalStateException("Required classpath test data file not found: " + resourceName);
        }

        Properties properties = new Properties();
        try (InputStream input = resource) {
            properties.load(input);
        } catch (IOException | IllegalArgumentException exception) {
            throw new IllegalStateException("Unable to load classpath test data file: " + resourceName, exception);
        }
        return properties;
    }
}

