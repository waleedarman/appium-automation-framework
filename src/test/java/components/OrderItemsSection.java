package components;

import base.BasePage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;

/** Reads the shared cart and order-review product rows. */
public final class OrderItemsSection extends BasePage {

    private static final String CART_ITEMS_LIST_ID = "com.saucelabs.mydemoapp.android:id/productRV";
    private static final String REVIEW_ITEMS_LIST_ID = "com.saucelabs.mydemoapp.android:id/placeOrderRV";
    private static final String PRODUCT_TITLE_ID = "com.saucelabs.mydemoapp.android:id/titleTV";
    private static final String PRODUCT_PRICE_ID = "com.saucelabs.mydemoapp.android:id/priceTV";
    private static final String PRODUCT_QUANTITY_ID = "com.saucelabs.mydemoapp.android:id/noTV";

    @AndroidFindBy(id = CART_ITEMS_LIST_ID)
    private WebElement cartItemsList;

    @AndroidFindBy(id = REVIEW_ITEMS_LIST_ID)
    private WebElement reviewItemsList;

    public OrderItemsSection(AndroidDriver driver) {
        super(driver);
    }

    public String getProductName(String expectedProductName) {
        WebElement itemContainer = findItemContainer(expectedProductName);
        WebElement productName = findProductValue(itemContainer, PRODUCT_TITLE_ID, "name", expectedProductName);
        return getElementText(productName).trim();
    }

    public int getProductQuantity(String expectedProductName) {
        WebElement itemContainer = findItemContainer(expectedProductName);
        WebElement quantity = findProductValue(itemContainer, PRODUCT_QUANTITY_ID, "quantity", expectedProductName);
        String displayedQuantity = getElementText(quantity).trim();
        try {
            return Integer.parseInt(displayedQuantity);
        } catch (NumberFormatException exception) {
            throw new IllegalStateException(
                    "Displayed quantity for '" + expectedProductName + "' is not a valid integer: '"
                            + displayedQuantity + "'.",
                    exception);
        }
    }

    public String getProductPrice(String expectedProductName) {
        WebElement itemContainer = findItemContainer(expectedProductName);
        WebElement price = findProductValue(itemContainer, PRODUCT_PRICE_ID, "price", expectedProductName);
        return getElementText(price);
    }

    private WebElement findItemContainer(String expectedProductName) {
        if (expectedProductName == null || expectedProductName.isBlank()) {
            throw new IllegalArgumentException("Product name must not be null or blank.");
        }

        waitUntilAnyVisible("order items list", cartItemsList, reviewItemsList);

        // Absolute xpath is required: UiAutomator2 relative child axes from a RecyclerView element
        // do not return the visible android.view.ViewGroup rows that appear in the page source.
        String itemXPath = "//*[@resource-id=" + toXPathLiteral(CART_ITEMS_LIST_ID)
                + " or @resource-id=" + toXPathLiteral(REVIEW_ITEMS_LIST_ID) + "]"
                + "/android.view.ViewGroup["
                + ".//*[@resource-id=" + toXPathLiteral(PRODUCT_TITLE_ID)
                + " and @text=" + toXPathLiteral(expectedProductName) + "]]";

        try {
            return getDriver().findElement(AppiumBy.xpath(itemXPath));
        } catch (NoSuchElementException exception) {
            throw new NoSuchElementException(
                    "Product '" + expectedProductName + "' was not found in the displayed order items.",
                    exception);
        }
    }

    private WebElement findProductValue(
            WebElement itemContainer,
            String resourceId,
            String valueName,
            String expectedProductName) {
        try {
            return itemContainer.findElement(AppiumBy.id(resourceId));
        } catch (NoSuchElementException exception) {
            throw new IllegalStateException(
                    "The order-item container for product '" + expectedProductName
                            + "' does not expose a " + valueName + " element.",
                    exception);
        }
    }
}
