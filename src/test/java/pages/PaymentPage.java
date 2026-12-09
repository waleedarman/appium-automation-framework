package pages;

import base.BasePage;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import models.PaymentDetails;
import org.openqa.selenium.WebElement;

/** Payment details form in checkout. */
public class PaymentPage extends BasePage {

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/enterPaymentTitleTV")
    private WebElement checkoutTitle;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/nameET")
    private WebElement cardholderNameInput;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/cardNumberET")
    private WebElement cardNumberInput;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/expirationDateET")
    private WebElement expirationDateInput;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/securityCodeET")
    private WebElement securityCodeInput;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/paymentBtn")
    private WebElement reviewOrderButton;

    public PaymentPage(AndroidDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        waitUntilVisible(checkoutTitle);
        return true;
    }

    public void enterPaymentDetails(PaymentDetails details) {
        if (details == null) {
            throw new IllegalArgumentException("Payment details must not be null.");
        }
        replaceTextAndDismissKeyboard(cardholderNameInput, details.getCardholderName());
        replaceTextAndDismissKeyboard(cardNumberInput, details.getCardNumber());
        replaceTextAndDismissKeyboard(expirationDateInput, details.getExpirationDate());
        replaceTextAndDismissKeyboard(securityCodeInput, details.getSecurityCode());
    }

    public void reviewOrder() {
        hideKeyboard();
        click(reviewOrderButton);
    }
}
