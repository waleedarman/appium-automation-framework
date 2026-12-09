package pages;

import base.BasePage;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.WebElement;

/** Order completion confirmation screen. */
public class CheckoutCompletePage extends BasePage {

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/completeTV")
    private WebElement completionTitle;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/thankYouTV")
    private WebElement confirmationMessage;

    public CheckoutCompletePage(AndroidDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        waitUntilVisible(completionTitle);
        return true;
    }

    public String getConfirmationMessage() {
        return getElementText(confirmationMessage);
    }
}
