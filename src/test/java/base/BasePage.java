package base;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;
import java.util.function.Supplier;

/** Shared driver-backed behavior for framework page objects. */
public abstract class BasePage {

    private final Wait<WebDriver> wait;
    private final AndroidDriver driver;

    protected BasePage(AndroidDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("AndroidDriver must not be null when creating a page object.");
        }
        this.driver = driver;
        int waitSeconds = ConfigReader.getInt("explicit.wait");
        if (waitSeconds <= 0) {
            throw new IllegalArgumentException("Configuration property 'explicit.wait' must be greater than zero.");
        }
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(waitSeconds))
                .ignoring(StaleElementReferenceException.class);
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ZERO), this);
    }

    protected final WebElement waitUntilVisible(WebElement element) {
        validateElement(element);
        return performInteraction("wait for element to become visible", () ->
                wait.until(ExpectedConditions.visibilityOf(element)));
    }

    protected final void waitUntilAnyVisible(String description, WebElement... elements) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Wait description must not be null or blank.");
        }
        if (elements == null || elements.length == 0) {
            throw new IllegalArgumentException("At least one element is required for a visibility wait.");
        }
        for (WebElement element : elements) {
            validateElement(element);
        }

        performInteraction("wait for " + description + " to become visible", () ->
                wait.until(ignored -> {
                    for (WebElement element : elements) {
                        if (isDisplayed(element)) {
                            return true;
                        }
                    }
                    return false;
                }));
    }

    protected final void click(WebElement element) {
        validateElement(element);
        performInteraction("click element", () -> {
            wait.until(ExpectedConditions.elementToBeClickable(element)).click();
            return null;
        });
    }

    protected final void typeText(WebElement element, String text) {
        validateElement(element);
        if (text == null) {
            throw new IllegalArgumentException("Text to enter must not be null.");
        }

        performInteraction("type text into input", () -> {
            WebElement input = wait.until(ExpectedConditions.elementToBeClickable(element));
            if (!text.isEmpty()) {
                input.sendKeys(text);
            }
            return null;
        });
    }

    protected final void replaceText(WebElement element, String text) {
        validateElement(element);
        if (text == null) {
            throw new IllegalArgumentException("Text to enter must not be null.");
        }
        clearInput(element);
        typeText(element, text);
    }

    protected final void replaceTextAndDismissKeyboard(WebElement element, String text) {
        replaceText(element, text);
        hideKeyboard();
    }

    protected final void hideKeyboard() {
        performInteraction("hide the keyboard", () -> {
            if (driver.isKeyboardShown()) {
                driver.hideKeyboard();
            }
            return null;
        });
    }

    protected final void clearInput(WebElement element) {
        validateElement(element);
        performInteraction("clear input", () -> {
            wait.until(ExpectedConditions.elementToBeClickable(element)).clear();
            return null;
        });
    }

    protected final String getElementText(WebElement element) {
        validateElement(element);
        return performInteraction("read element text", () ->
                wait.until(ExpectedConditions.visibilityOf(element)).getText());
    }

    protected final boolean isDisplayed(WebElement element) {
        validateElement(element);
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException expectedMissingElement) {
            return false;
        } catch (RuntimeException interactionFailure) {
            throw new IllegalStateException("Failed to check whether the element is displayed.", interactionFailure);
        }
    }

    protected final AndroidDriver getDriver() {
        return driver;
    }

    protected final String toXPathLiteral(String value) {
        if (value == null) {
            throw new IllegalArgumentException("XPath literal value must not be null.");
        }
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }
        return "concat('" + value.replace("'", "',\"'\",'") + "')";
    }

    private <T> T performInteraction(String action, Supplier<T> interaction) {
        try {
            return interaction.get();
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Failed to " + action + ".", exception);
        }
    }

    private void validateElement(WebElement element) {
        if (element == null) {
            throw new IllegalArgumentException("WebElement must not be null.");
        }
    }
}

