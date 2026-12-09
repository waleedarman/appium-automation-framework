package pages;

import base.BasePage;
import components.AppHeader;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebElement;

import java.util.List;
import java.util.Map;

/** Product catalog state and product-card interactions. */
public class ProductsPage extends BasePage {

    private static final int MAX_SCROLL_ATTEMPTS = 20;
    private static final double SCROLL_PERCENT = 0.75;
    private static final String PRODUCT_TITLE_LABEL = "Product Title";
    private static final String PRODUCT_IMAGE_LABEL = "Product Image";
    private static final String PRODUCT_PRICE_LABEL = "Product Price";

    private final AppHeader appHeader;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/productTV")
    private WebElement productsTitle;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/scrollView")
    private WebElement scrollContainer;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/productRV")
    private WebElement productsList;

    @AndroidFindBy(accessibility = PRODUCT_TITLE_LABEL)
    private List<WebElement> productTitles;

    public ProductsPage(AndroidDriver driver) {
        super(driver);
        this.appHeader = new AppHeader(driver);
    }

    public String getTitle() {
        return getElementText(productsTitle);
    }

    public boolean isDisplayed() {
        return isDisplayed(productsTitle);
    }

    public int getCartItemCount() {
        return appHeader.getCartItemCount();
    }

    public void openCart() {
        appHeader.openCart();
    }

    public boolean isProductVisible(String productName) {
        validateProductName(productName);
        return findVisibleProductTitle(productName) != null;
    }

    /**
     * Scrolls through the catalog until the named product is visible.
     *
     * @return the number of scroll gestures performed
     */
    public int scrollToProduct(String productName) {
        validateProductName(productName);
        if (isProductVisible(productName)) {
            return 0;
        }

        int scrollCount = 0;
        while (scrollCount < MAX_SCROLL_ATTEMPTS) {
            boolean canScrollFurther = scrollDown();
            scrollCount++;
            if (isProductVisible(productName)) {
                return scrollCount;
            }
            if (!canScrollFurther) {
                break;
            }
        }

        throw new NoSuchElementException(
                "Product '" + productName + "' was not found after " + scrollCount
                        + " scroll gesture(s) or the catalog reached its end.");
    }

    public String getProductPrice(String productName) {
        requireVisibleProductTitle(productName);
        WebElement price = findCardElement(
                productName, "android.widget.TextView", PRODUCT_PRICE_LABEL);
        return getElementText(price);
    }

    public void openProductByName(String productName) {
        requireVisibleProductTitle(productName);
        WebElement productImage = findCardElement(
                productName, "android.widget.ImageView", PRODUCT_IMAGE_LABEL);
        click(productImage);
    }

    private boolean scrollDown() {
        WebElement container = waitUntilVisible(scrollContainer);
        try {
            Object result = getDriver().executeScript(
                    "mobile: scrollGesture",
                    Map.of(
                            "elementId", ((RemoteWebElement) container).getId(),
                            "direction", "down",
                            "percent", SCROLL_PERCENT));
            if (result instanceof Boolean canScrollFurther) {
                return canScrollFurther;
            }
            throw new IllegalStateException("UiAutomator2 scrollGesture did not return a scroll state.");
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to scroll the Products catalog with UiAutomator2.", exception);
        }
    }

    private WebElement findVisibleProductTitle(String productName) {
        waitUntilVisible(productsList);
        for (WebElement productTitle : productTitles) {
            if (isDisplayed(productTitle) && productName.equals(productTitle.getText().trim())) {
                return productTitle;
            }
        }
        return null;
    }

    private WebElement requireVisibleProductTitle(String productName) {
        validateProductName(productName);
        WebElement productTitle = findVisibleProductTitle(productName);
        if (productTitle == null) {
            throw new NoSuchElementException(
                    "Product '" + productName + "' is not currently visible in the Products catalog.");
        }
        return productTitle;
    }

    private WebElement findCardElement(String productName, String elementClass, String accessibilityLabel) {
        String cardXPath = "//android.view.ViewGroup[android.widget.TextView[@content-desc="
                + toXPathLiteral(PRODUCT_TITLE_LABEL)
                + " and @text=" + toXPathLiteral(productName) + "]]";
        String elementXPath = cardXPath + "/" + elementClass + "[@content-desc="
                + toXPathLiteral(accessibilityLabel) + "]";

        try {
            return getDriver().findElement(AppiumBy.xpath(elementXPath));
        } catch (NoSuchElementException exception) {
            throw new IllegalStateException(
                    "Could not locate " + accessibilityLabel + " in the product card for '" + productName + "'.",
                    exception);
        }
    }

    private void validateProductName(String productName) {
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name must not be null or blank.");
        }
    }
}

