package pages;

import base.BasePage;
import components.AppHeader;
import components.OrderItemsSection;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.WebElement;

/** Cart contents and displayed totals. */
public class CartPage extends BasePage {

    private final OrderItemsSection orderItems;
    private final AppHeader appHeader;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/productTV")
    private WebElement cartTitle;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/totalPriceTV")
    private WebElement cartTotal;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/cartBt")
    private WebElement proceedToCheckoutButton;

    public CartPage(AndroidDriver driver) {
        super(driver);
        this.orderItems = new OrderItemsSection(driver);
        this.appHeader = new AppHeader(driver);
    }

    public boolean isDisplayed() {
        waitUntilVisible(cartTotal);
        waitUntilVisible(cartTitle);
        return true;
    }

    public boolean isCurrentlyDisplayed() {
        return isDisplayed(cartTotal);
    }

    public int getCartItemCount() {
        return appHeader.getCartItemCount();
    }

    public String getProductName(String expectedProductName) {
        return orderItems.getProductName(expectedProductName);
    }

    public int getProductQuantity(String expectedProductName) {
        return orderItems.getProductQuantity(expectedProductName);
    }

    public String getProductPrice(String expectedProductName) {
        return orderItems.getProductPrice(expectedProductName);
    }

    public String getDisplayedTotal() {
        return getElementText(cartTotal);
    }

    public void proceedToCheckout() {
        click(proceedToCheckoutButton);
    }
}
