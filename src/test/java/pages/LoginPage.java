package pages;

import base.BasePage;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.WebElement;

/** Login screen fields, validation messages, and actions. */
public class LoginPage extends BasePage {

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/loginTV")
    private WebElement loginTitle;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/nameET")
    private WebElement usernameInput;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/passwordET")
    private WebElement passwordInput;

    @AndroidFindBy(accessibility = "Tap to login with given credentials")
    private WebElement loginButton;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/nameErrorTV")
    private WebElement usernameError;

    @AndroidFindBy(id = "com.saucelabs.mydemoapp.android:id/passwordErrorTV")
    private WebElement passwordError;

    public LoginPage(AndroidDriver driver) {
        super(driver);
    }

    public String getTitle() {
        return getElementText(loginTitle);
    }

    public void enterUsername(String username) {
        replaceText(usernameInput, username);
    }

    public void enterPassword(String password) {
        replaceText(passwordInput, password);
    }

    public void submit() {
        click(loginButton);
    }

    public String getUsernameError() {
        return getElementText(usernameError);
    }

    public String getPasswordError() {
        return getElementText(passwordError);
    }

    public String getUsernameErrorIfDisplayed() {
        if (!isDisplayed(usernameError)) {
            return "";
        }
        return getElementText(usernameError);
    }

    public String getPasswordErrorIfDisplayed() {
        if (!isDisplayed(passwordError)) {
            return "";
        }
        return getElementText(passwordError);
    }
}
