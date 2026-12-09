package pages;

import base.BasePage;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.WebElement;

/** Actions and menu state checks for the application navigation drawer. */
public class MenuPage extends BasePage {

    @AndroidFindBy(accessibility = "View menu")
    private WebElement menuButton;

    @AndroidFindBy(accessibility = "Login Menu Item")
    private WebElement loginMenuItem;

    @AndroidFindBy(accessibility = "Logout Menu Item")
    private WebElement logoutMenuItem;

    @AndroidFindBy(uiAutomator = "new UiSelector().text(\"Catalog\")")
    private WebElement catalogMenuItem;

    @AndroidFindBy(uiAutomator = "new UiSelector().text(\"Reset App State\")")
    private WebElement resetAppStateMenuItem;

    @AndroidFindBy(id = "android:id/button1")
    private WebElement alertConfirmButton;

    public MenuPage(AndroidDriver driver) {
        super(driver);
    }

    public boolean isMenuButtonDisplayed() {
        return isDisplayed(menuButton);
    }

    public void openMenu() {
        if (isNavigationMenuOpen()) {
            return;
        }
        click(menuButton);
        waitUntilAnyVisible(
                "navigation menu content",
                loginMenuItem,
                logoutMenuItem,
                resetAppStateMenuItem,
                catalogMenuItem);
    }

    public void selectLoginMenuItem() {
        click(loginMenuItem);
    }

    public void selectLogoutMenuItem() {
        click(logoutMenuItem);
    }

    public void selectCatalogMenuItem() {
        click(catalogMenuItem);
    }

    public void resetAppState() {
        click(resetAppStateMenuItem);
        click(alertConfirmButton);
        click(alertConfirmButton);
    }

    public boolean isAlertConfirmDisplayed() {
        return isDisplayed(alertConfirmButton);
    }

    public void confirmAlert() {
        click(alertConfirmButton);
    }

    public boolean isLoginMenuItemDisplayed() {
        return isDisplayed(loginMenuItem);
    }

    public boolean isLogoutMenuItemDisplayed() {
        return isDisplayed(logoutMenuItem);
    }

    private boolean isNavigationMenuOpen() {
        return isDisplayed(loginMenuItem)
                || isDisplayed(logoutMenuItem)
                || isDisplayed(resetAppStateMenuItem)
                || isDisplayed(catalogMenuItem);
    }
}
