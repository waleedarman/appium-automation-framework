package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pages.LoginPage;
import pages.MenuPage;
import pages.ProductsPage;
import utils.TestDataReader;

/** Login behavior coverage against the installed My Demo App. */
public class LoginTest extends BaseTest {

    @Test
    public void validLoginDisplaysProductsAndLogoutOption() {
        LoginPage loginPage = openLoginPage();

        loginPage.enterUsername(TestDataReader.getString("login.valid.username"));
        loginPage.enterPassword(TestDataReader.getString("login.demo.password"));
        loginPage.submit();

        ProductsPage productsPage = new ProductsPage(driver);
        Assert.assertEquals(productsPage.getTitle(), "Products",
                "A valid login should display the Products page.");

        MenuPage menuPage = new MenuPage(driver);
        menuPage.openMenu();
        Assert.assertTrue(menuPage.isLogoutMenuItemDisplayed(),
                "An authenticated session should expose the Logout menu item.");
    }

    @Test
    public void lockedAccountIsRejected() {
        LoginPage loginPage = openLoginPage();

        loginPage.enterUsername(TestDataReader.getString("login.locked.username"));
        loginPage.enterPassword(TestDataReader.getString("login.demo.password"));
        loginPage.submit();

        assertLoginRejected(
                loginPage,
                TestDataReader.getString("login.expected.no.error"),
                TestDataReader.getString("login.error.user.locked"),
                "locked account");
    }

    @Test(dataProvider = "emptyCredentialScenarios")
    public void emptyCredentialsShowExpectedValidation(
            String scenario,
            String username,
            String password,
            String expectedUsernameError,
            String expectedPasswordError) {
        LoginPage loginPage = openLoginPage();

        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
        loginPage.submit();

        assertLoginRejected(loginPage, expectedUsernameError, expectedPasswordError, scenario);
    }

    @DataProvider(name = "emptyCredentialScenarios")
    public Object[][] emptyCredentialScenarios() {
        String emptyValue = TestDataReader.getString("login.empty");
        String noError = TestDataReader.getString("login.expected.no.error");
        String validUsername = TestDataReader.getString("login.valid.username");
        String validPassword = TestDataReader.getString("login.demo.password");
        String usernameRequired = TestDataReader.getString("login.error.username.required");
        String passwordRequired = TestDataReader.getString("login.error.password.required");

        return new Object[][]{
                {
                        "empty username",
                        emptyValue,
                        validPassword,
                        usernameRequired,
                        noError
                },
                {
                        "empty password",
                        validUsername,
                        emptyValue,
                        noError,
                        passwordRequired
                },
                {
                        "both fields empty",
                        emptyValue,
                        emptyValue,
                        usernameRequired,
                        noError
                }
        };
    }

    private LoginPage openLoginPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        Assert.assertEquals(productsPage.getTitle(), "Products",
                "Each login test should start on a fresh Products page.");

        MenuPage menuPage = new MenuPage(driver);
        menuPage.openMenu();
        menuPage.selectLoginMenuItem();

        LoginPage loginPage = new LoginPage(driver);
        Assert.assertEquals(loginPage.getTitle(), "Login",
                "The Login page should be displayed before submitting credentials.");
        return loginPage;
    }

    private void assertLoginRejected(
            LoginPage loginPage,
            String expectedUsernameError,
            String expectedPasswordError,
            String scenario) {
        Assert.assertEquals(
                loginPage.getTitle(),
                "Login",
                scenario + ": rejected login should leave the Login page displayed.");

        String actualUsernameError = expectedUsernameError.isEmpty()
                ? loginPage.getUsernameErrorIfDisplayed()
                : loginPage.getUsernameError();
        String actualPasswordError = expectedPasswordError.isEmpty()
                ? loginPage.getPasswordErrorIfDisplayed()
                : loginPage.getPasswordError();

        SoftAssert assertions = new SoftAssert();
        assertions.assertEquals(
                actualUsernameError,
                expectedUsernameError,
                scenario + ": username validation message should match.");
        assertions.assertEquals(
                actualPasswordError,
                expectedPasswordError,
                scenario + ": password validation message should match.");

        ProductsPage productsPage = new ProductsPage(driver);
        assertions.assertFalse(productsPage.isDisplayed(),
                scenario + ": rejected login must not display Products or authenticate the user.");
        assertions.assertAll();
    }
}
