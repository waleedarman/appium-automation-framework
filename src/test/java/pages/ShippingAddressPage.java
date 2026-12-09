package pages;

import base.BasePage;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import models.ShippingAddress;
import org.openqa.selenium.WebElement;

/** Shipping address form in checkout. */
public class ShippingAddressPage extends BasePage {

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/checkoutTitleTV")
    private WebElement checkoutTitle;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/fullNameET")
    private WebElement fullNameInput;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/address1ET")
    private WebElement addressLine1Input;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/address2ET")
    private WebElement addressLine2Input;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/cityET")
    private WebElement cityInput;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/stateET")
    private WebElement stateInput;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/zipET")
    private WebElement postalCodeInput;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/countryET")
    private WebElement countryInput;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/paymentBtn")
    private WebElement continueToPaymentButton;

    public ShippingAddressPage(AndroidDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        waitUntilVisible(checkoutTitle);
        return true;
    }

    public void enterShippingAddress(ShippingAddress address) {
        if (address == null) {
            throw new IllegalArgumentException("Shipping address must not be null.");
        }
        replaceTextAndDismissKeyboard(fullNameInput, address.getFullName());
        replaceTextAndDismissKeyboard(addressLine1Input, address.getAddressLine1());
        replaceTextAndDismissKeyboard(addressLine2Input, address.getAddressLine2());
        replaceTextAndDismissKeyboard(cityInput, address.getCity());
        replaceTextAndDismissKeyboard(stateInput, address.getState());
        replaceTextAndDismissKeyboard(postalCodeInput, address.getPostalCode());
        replaceTextAndDismissKeyboard(countryInput, address.getCountry());
    }

    public void continueToPayment() {
        hideKeyboard();
        click(continueToPaymentButton);
    }
}
