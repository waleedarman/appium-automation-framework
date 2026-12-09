package utils;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.appmanagement.ApplicationState;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.FluentWait;

import java.time.Duration;

/** App-level lifecycle operations, separate from page interactions. */
public final class ApplicationLifecycle {

    private final AndroidDriver driver;
    private final String appPackage;

    public ApplicationLifecycle(AndroidDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("AndroidDriver must not be null for application lifecycle operations.");
        }
        this.driver = driver;
        this.appPackage = ConfigReader.getString("app.package");
    }

    /** Sends the app to the device background without automatically restoring it. */
    public void sendToBackground() {
        try {
            driver.runAppInBackground(Duration.ofSeconds(-1));
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to send application '" + appPackage + "' to the background.", exception);
        }
    }

    /** Activates the configured app package in the current driver session. */
    public void activate() {
        try {
            driver.activateApp(appPackage);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to activate application '" + appPackage + "'.", exception);
        }
    }

    /** Waits until Appium reports the configured app in the requested lifecycle state. */
    public void waitUntilState(ApplicationState expectedState, Duration timeout) {
        if (expectedState == null) {
            throw new IllegalArgumentException("Expected application state must not be null.");
        }
        if (timeout == null || timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException("Application state timeout must be greater than zero.");
        }

        try {
            new FluentWait<>(driver).withTimeout(timeout).until(
                    activeDriver -> activeDriver.queryAppState(appPackage) == expectedState);
        } catch (TimeoutException exception) {
            throw new IllegalStateException(
                    "Application '" + appPackage + "' did not reach state " + expectedState
                            + " within " + timeout.toSeconds() + " seconds.",
                    exception);
        } catch (RuntimeException exception) {
            throw new IllegalStateException(
                    "Unable to query lifecycle state for application '" + appPackage + "'.", exception);
        }
    }

    public ApplicationState getState() {
        try {
            return driver.queryAppState(appPackage);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to query lifecycle state for application '" + appPackage + "'.", exception);
        }
    }
}
