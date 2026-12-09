package pages;

import base.BasePage;
import components.AppHeader;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.WebElement;

/** Product name, price, and page state for a selected catalog item. */
public class ProductDetailsPage extends BasePage {

    private final AppHeader appHeader;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/productTV")
    private WebElement productName;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/priceTV")
    private WebElement productPrice;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/noTV")
    private WebElement selectedQuantity;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/plusIV")
    private WebElement increaseQuantityButton;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/minusIV")
    private WebElement decreaseQuantityButton;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/cartBt")
    private WebElement addToCartButton;

    public ProductDetailsPage(AndroidDriver driver) {
        super(driver);
        this.appHeader = new AppHeader(driver);
    }

    public String getProductName() {
        return getElementText(productName);
    }

    public String getProductPrice() {
        return getElementText(productPrice);
    }

    public int getSelectedQuantity() {
        String displayedQuantity = getElementText(selectedQuantity).trim();
        try {
            return Integer.parseInt(displayedQuantity);
        } catch (NumberFormatException exception) {
            throw new IllegalStateException(
                    "Selected product quantity is not a valid integer: '" + displayedQuantity + "'.", exception);
        }
    }

    public void setSelectedQuantity(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Selected product quantity must be at least 1.");
        }

        int currentQuantity = getSelectedQuantity();
        while (currentQuantity < quantity) {
            click(increaseQuantityButton);
            currentQuantity++;
        }
        while (currentQuantity > quantity) {
            click(decreaseQuantityButton);
            currentQuantity--;
        }
    }

    public void addSelectedProductToCart() {
        click(addToCartButton);
    }

    public int getCartItemCount() {
        return appHeader.getCartItemCount();
    }

    public void openCart() {
        appHeader.openCart();
    }

    public boolean isDisplayed() {
        waitUntilVisible(productName);
        return true;
    }
}

