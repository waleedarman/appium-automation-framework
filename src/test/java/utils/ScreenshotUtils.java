package utils;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.OutputType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/** Captures and stores Android screenshots for test diagnostics. */
public final class ScreenshotUtils {

    private static final Path SCREENSHOT_DIRECTORY = Path.of("target", "screenshots");
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {
    }

    /** Captures a PNG screenshot and returns its absolute path. */
    public static Path captureScreenshot(AndroidDriver driver, String testMethodName) {
        if (driver == null) {
            throw new IllegalArgumentException("AndroidDriver must not be null when capturing a screenshot.");
        }

        String safeMethodName = sanitizeFileName(testMethodName);
        try {
            byte[] screenshotBytes = driver.getScreenshotAs(OutputType.BYTES);
            if (screenshotBytes == null || screenshotBytes.length == 0) {
                throw new IllegalStateException("Appium returned an empty screenshot.");
            }

            Files.createDirectories(SCREENSHOT_DIRECTORY);
            Path screenshotPath = createUniqueScreenshotPath(safeMethodName);
            Files.write(screenshotPath, screenshotBytes, StandardOpenOption.WRITE);
            return screenshotPath.toAbsolutePath();
        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException(
                    "Unable to capture or save a PNG screenshot for test '" + safeMethodName + "'.", exception);
        }
    }

    private static Path createUniqueScreenshotPath(String testMethodName) throws IOException {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        String uniqueSuffix = UUID.randomUUID().toString();
        Path screenshotPath = SCREENSHOT_DIRECTORY.resolve(
                testMethodName + "_" + timestamp + "_" + uniqueSuffix + ".png");
        return Files.createFile(screenshotPath);
    }

    private static String sanitizeFileName(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("Test method name must not be null or blank.");
        }

        String sanitizedName = fileName.replaceAll("[\\x00-\\x1F<>:\"/\\\\|?*]", "_")
                .replaceAll("[ .]+$", "");
        if (sanitizedName.isBlank()) {
            throw new IllegalArgumentException("Test method name contains no valid filename characters.");
        }

        if (isReservedWindowsFileName(sanitizedName)) {
            sanitizedName = "_" + sanitizedName;
        }
        return sanitizedName;
    }

    private static boolean isReservedWindowsFileName(String fileName) {
        String nameWithoutExtension = fileName.split("\\.", 2)[0];
        return nameWithoutExtension.matches("(?i)CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9]");
    }
}
