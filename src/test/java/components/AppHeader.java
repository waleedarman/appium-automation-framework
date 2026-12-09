package components;

import base.BasePage;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.WebElement;

/** Shared application header actions and cart badge state. */
public final class AppHeader extends BasePage {

    @AndroidFindBy(accessibility = "View cart")
    private WebElement cartButton;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/cartTV")
    private WebElement cartCountBadge;

    public AppHeader(AndroidDriver driver) {
        super(driver);
    }

    public int getCartItemCount() {
        if (!isDisplayed(cartCountBadge)) {
            return 0;
        }

        String displayedCount = getElementText(cartCountBadge).trim();
        try {
            return Integer.parseInt(displayedCount);
        } catch (NumberFormatException exception) {
            throw new IllegalStateException(
                    "Cart count badge contains a non-numeric value: '" + displayedCount + "'.", exception);
        }
    }

    public void openCart() {
        click(cartButton);
    }
}
