package pages;

import base.BasePage;
import components.OrderItemsSection;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.WebElement;

/** Order line items, shipping summary, and totals before placing the order. */
public class ReviewOrderPage extends BasePage {

    private final OrderItemsSection orderItems;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/checkoutTitleTV")
    private WebElement checkoutTitle;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/fullNameTV")
    private WebElement shippingFullName;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/addressTV")
    private WebElement shippingAddressLine1;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/cityTV")
    private WebElement shippingCityAndState;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/countryTV")
    private WebElement shippingCountryAndPostalCode;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/itemNumberTV")
    private WebElement displayedItemCount;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/totalAmountTV")
    private WebElement finalTotal;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/paymentBtn")
    private WebElement placeOrderButton;

    public ReviewOrderPage(AndroidDriver driver) {
        super(driver);
        this.orderItems = new OrderItemsSection(driver);
    }

    public boolean isDisplayed() {
        waitUntilVisible(checkoutTitle);
        return true;
    }

    public String getProductName(String expectedProductName) {
        return orderItems.getProductName(expectedProductName);
    }

    public int getDisplayedItemCount() {
        String displayedCount = getElementText(displayedItemCount).trim();
        StringBuilder numericCount = new StringBuilder();
        for (int index = 0; index < displayedCount.length(); index++) {
            int digit = Character.digit(displayedCount.charAt(index), 10);
            if (digit >= 0) {
                numericCount.append(digit);
            } else if (!numericCount.isEmpty()) {
                break;
            }
        }
        try {
            return Integer.parseInt(numericCount.toString());
        } catch (NumberFormatException exception) {
            throw new IllegalStateException(
                    "Displayed order item count is not a valid integer: '" + displayedCount + "'.", exception);
        }
    }

    public String getProductPrice(String expectedProductName) {
        return orderItems.getProductPrice(expectedProductName);
    }

    public String getShippingFullName() {
        return getElementText(shippingFullName);
    }

    public String getShippingAddressLine1() {
        return getElementText(shippingAddressLine1);
    }

    public String getShippingCityAndState() {
        return getElementText(shippingCityAndState);
    }

    public String getShippingCountryAndPostalCode() {
        return getElementText(shippingCountryAndPostalCode);
    }

    public String getDisplayedFinalTotal() {
        return getElementText(finalTotal);
    }

    public void placeOrder() {
        click(placeOrderButton);
    }
}
