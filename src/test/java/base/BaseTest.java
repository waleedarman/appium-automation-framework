package base;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import pages.MenuPage;
import pages.ProductsPage;
import utils.ApplicationLifecycle;
import utils.ConfigReader;
import utils.ScreenshotUtils;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Provides an independent Appium driver session for each test method. */
public abstract class BaseTest {

    private static final Logger LOGGER = Logger.getLogger(BaseTest.class.getName());

    protected AndroidDriver driver;

    @BeforeMethod
    protected void setUp() {
        try {
            driver = new AndroidDriver(createServerUrl(), createOptions());
            resetApplicationState();
        } catch (RuntimeException setupFailure) {
            closeDriver(setupFailure);
            throw new IllegalStateException(
                    "BaseTest @BeforeMethod setup failed while initializing the Android Appium session.",
                    setupFailure);
        }
    }

    @AfterMethod(alwaysRun = true)
    protected void tearDown(ITestResult testResult) {
        Throwable primaryFailure = testResult.getThrowable();
        try {
            captureFailureScreenshot(testResult, primaryFailure);
        } finally {
            closeDriver(primaryFailure);
        }
    }

    private void resetApplicationState() {
        ApplicationLifecycle lifecycle = new ApplicationLifecycle(driver);
        lifecycle.activate();

        MenuPage menuPage = new MenuPage(driver);

        ensureNavigationMenuAccessible(menuPage);
        dismissStaleAlerts(menuPage);
        menuPage.openMenu();
        menuPage.resetAppState();

        // Reset clears cart/session data but keeps the current screen (Cart, Login, etc.).
        ensureNavigationMenuAccessible(menuPage);
        menuPage.openMenu();
        menuPage.selectCatalogMenuItem();

        ProductsPage productsPage = new ProductsPage(driver);
        if (!"Products".equals(productsPage.getTitle())) {
            throw new IllegalStateException("Catalog should leave the app on the Products page after reset.");
        }
        if (productsPage.getCartItemCount() != 0) {
            throw new IllegalStateException("Reset App State should leave the cart empty.");
        }

        // Reset App State clears cart data but does not log the user out.
        menuPage = new MenuPage(driver);
        menuPage.openMenu();
        if (menuPage.isLogoutMenuItemDisplayed()) {
            menuPage.selectLogoutMenuItem();
            menuPage = new MenuPage(driver);
            ensureNavigationMenuAccessible(menuPage);
            menuPage.openMenu();
        }
        if (!menuPage.isLoginMenuItemDisplayed()) {
            throw new IllegalStateException("Setup must leave the user logged out.");
        }
        menuPage.selectCatalogMenuItem();

        productsPage = new ProductsPage(driver);
        if (!"Products".equals(productsPage.getTitle())) {
            throw new IllegalStateException("The app must remain on the Products page after reset verification.");
        }
    }

    private void dismissStaleAlerts(MenuPage menuPage) {
        if (menuPage.isAlertConfirmDisplayed()) {
            menuPage.confirmAlert();
        }
        if (menuPage.isAlertConfirmDisplayed()) {
            menuPage.confirmAlert();
        }
    }

    private void ensureNavigationMenuAccessible(MenuPage menuPage) {
        if (menuPage.isMenuButtonDisplayed()) {
            return;
        }

        dismissStaleAlerts(menuPage);
        if (menuPage.isMenuButtonDisplayed()) {
            return;
        }

        throw new IllegalStateException(
                "Unable to reach a screen that exposes the navigation menu for Reset App State.");
    }

    private void captureFailureScreenshot(ITestResult testResult, Throwable primaryFailure) {
        if (testResult.getStatus() != ITestResult.FAILURE || driver == null) {
            return;
        }

        String testMethodName = testResult.getMethod().getMethodName();
        try {
            String screenshotPath = ScreenshotUtils.captureScreenshot(driver, testMethodName).toString();
            testResult.setAttribute("screenshotPath", screenshotPath);
            LOGGER.info(() -> "Failure screenshot saved to: " + screenshotPath);
        } catch (RuntimeException screenshotFailure) {
            if (primaryFailure != null) {
                primaryFailure.addSuppressed(screenshotFailure);
            }
            LOGGER.log(Level.WARNING,
                    "Unable to capture failure screenshot for test '" + testMethodName + "'.",
                    screenshotFailure);
        }
    }

    private UiAutomator2Options createOptions() {
        return new UiAutomator2Options()
                .setPlatformName(ConfigReader.getString("platform.name"))
                .setAutomationName(ConfigReader.getString("automation.name"))
                .setDeviceName(ConfigReader.getString("device.name"))
                .setUdid(ConfigReader.getString("device.udid"))
                .setApp(ConfigReader.getString("app.path"))
                .setAppPackage(ConfigReader.getString("app.package"))
                .setAppWaitActivity(ConfigReader.getString("app.wait.activity"))
                .setAppWaitDuration(Duration.ofMillis(ConfigReader.getInt("app.wait.duration")))
                .setNoReset(ConfigReader.getBoolean("no.reset"))
                .setFullReset(ConfigReader.getBoolean("full.reset"))
                .setAutoGrantPermissions(ConfigReader.getBoolean("auto.grant.permissions"))
                .setIgnoreHiddenApiPolicyError(ConfigReader.getBoolean("ignore.hidden.api.policy.error"));
    }

    private URL createServerUrl() {
        String configuredUrl = ConfigReader.getString("appium.server.url");
        try {
            return URI.create(configuredUrl).toURL();
        } catch (IllegalArgumentException | MalformedURLException exception) {
            throw new IllegalArgumentException(
                    "Configuration property 'appium.server.url' must be a valid server URL: " + configuredUrl,
                    exception);
        }
    }

    private void closeDriver(Throwable primaryFailure) {
        AndroidDriver activeDriver = driver;
        driver = null;
        if (activeDriver == null) {
            return;
        }

        try {
            activeDriver.quit();
        } catch (RuntimeException cleanupFailure) {
            if (primaryFailure != null) {
                primaryFailure.addSuppressed(cleanupFailure);
            } else {
                throw new IllegalStateException("Failed to close the Android Appium session.", cleanupFailure);
            }
        }
    }
}
