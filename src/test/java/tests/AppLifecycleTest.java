package tests;

import base.BaseTest;
import io.appium.java_client.appmanagement.ApplicationState;
import org.openqa.selenium.remote.SessionId;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pages.CartPage;
import pages.ProductDetailsPage;
import pages.ProductsPage;
import utils.ApplicationLifecycle;
import utils.MoneyParser;
import utils.TestDataReader;

import java.math.BigDecimal;
import java.time.Duration;

/** Verifies that cart state survives backgrounding and foregrounding the same app session. */
public class AppLifecycleTest extends BaseTest {

    private static final String LIFECYCLE_DATA_FILE = "lifecycle-test-data.properties";
    private static final String CART_DATA_FILE = "cart-test-data.properties";
    private static final String PRODUCT_DATA_FILE = "products-test-data.properties";

    @Test
    public void retainsCartContentsWhenApplicationReturnsFromBackground() {
        ProductsPage productsPage = new ProductsPage(driver);
        Assert.assertEquals(productsPage.getTitle(), "Products",
                "The app should start on the Products page.");
        Assert.assertEquals(productsPage.getCartItemCount(), 0,
                "The cart should be empty at the start of this independent session.");

        String expectedProductName = TestDataReader.getString(PRODUCT_DATA_FILE, "product.name");
        String expectedUnitPrice = TestDataReader.getString(PRODUCT_DATA_FILE, "product.expected.price");
        int expectedQuantity = TestDataReader.getInt(CART_DATA_FILE, "cart.expected.quantity");
        int expectedCartCount = TestDataReader.getInt(CART_DATA_FILE, "cart.expected.count");
        Duration stateTimeout = Duration.ofSeconds(
                TestDataReader.getInt(LIFECYCLE_DATA_FILE, "lifecycle.state.wait.timeout.seconds"));
        Assert.assertTrue(expectedQuantity > 0, "Configured product quantity must be greater than zero.");
        Assert.assertTrue(expectedCartCount > 0, "Configured cart count must be greater than zero.");

        productsPage.scrollToProduct(expectedProductName);
        productsPage.openProductByName(expectedProductName);
        ProductDetailsPage productDetailsPage = new ProductDetailsPage(driver);
        Assert.assertTrue(productDetailsPage.isDisplayed(), "Product details should be displayed.");
        Assert.assertEquals(productDetailsPage.getProductName(), expectedProductName,
                "The selected product should match test data.");
        productDetailsPage.setSelectedQuantity(expectedQuantity);
        productDetailsPage.addSelectedProductToCart();
        Assert.assertEquals(productDetailsPage.getCartItemCount(), expectedCartCount,
                "The cart badge should reflect the added product quantity.");
        productDetailsPage.openCart();

        CartPage cartPage = new CartPage(driver);
        Assert.assertTrue(cartPage.isDisplayed(), "The cart page should open after adding the product.");
        CartSnapshot beforeBackground = readCartSnapshot(cartPage, expectedProductName);
        BigDecimal independentlyCalculatedTotal = MoneyParser.parseAmount(expectedUnitPrice)
                .multiply(BigDecimal.valueOf(expectedQuantity));
        Assert.assertEquals(beforeBackground.productName(), expectedProductName,
                "The cart should contain the configured product.");
        Assert.assertEquals(beforeBackground.quantity(), expectedQuantity,
                "The cart should show the configured quantity.");
        Assert.assertEquals(beforeBackground.unitPrice(), expectedUnitPrice,
                "The cart unit price should match product test data.");
        Assert.assertEquals(MoneyParser.parseAmount(beforeBackground.displayedTotal()).compareTo(
                        independentlyCalculatedTotal), 0,
                "The initial cart total should equal independently calculated unit price times quantity.");
        Assert.assertEquals(beforeBackground.badgeCount(), expectedCartCount,
                "The cart badge should match the configured item count.");

        SessionId sessionBeforeBackground = driver.getSessionId();
        ApplicationLifecycle lifecycle = new ApplicationLifecycle(driver);
        lifecycle.sendToBackground();
        lifecycle.waitUntilState(ApplicationState.RUNNING_IN_BACKGROUND, stateTimeout);
        Assert.assertEquals(lifecycle.getState(), ApplicationState.RUNNING_IN_BACKGROUND,
                "The app should be in the background before reactivation.");

        lifecycle.activate();
        lifecycle.waitUntilState(ApplicationState.RUNNING_IN_FOREGROUND, stateTimeout);
        Assert.assertEquals(lifecycle.getState(), ApplicationState.RUNNING_IN_FOREGROUND,
                "The app should be in the foreground after reactivation.");
        Assert.assertEquals(driver.getSessionId(), sessionBeforeBackground,
                "Reactivation should retain the original Appium session.");

        if (!cartPage.isCurrentlyDisplayed()) {
            Assert.assertEquals(productsPage.getTitle(), "Products",
                    "After reactivation, the app should remain on Cart or return to Products.");
            productsPage.openCart();
        }
        Assert.assertTrue(cartPage.isDisplayed(), "The cart page should be available after reactivation.");

        CartSnapshot afterBackground = readCartSnapshot(cartPage, expectedProductName);
        SoftAssert assertions = new SoftAssert();
        assertions.assertEquals(afterBackground.productName(), beforeBackground.productName(),
                "Product name should remain unchanged after app reactivation.");
        assertions.assertEquals(afterBackground.quantity(), beforeBackground.quantity(),
                "Product quantity should remain unchanged after app reactivation.");
        assertions.assertEquals(afterBackground.unitPrice(), beforeBackground.unitPrice(),
                "Unit price should remain unchanged after app reactivation.");
        assertions.assertEquals(MoneyParser.parseAmount(afterBackground.displayedTotal()).compareTo(
                        MoneyParser.parseAmount(beforeBackground.displayedTotal())), 0,
                "Cart total should remain unchanged after app reactivation.");
        assertions.assertEquals(afterBackground.badgeCount(), beforeBackground.badgeCount(),
                "Cart badge should remain unchanged after app reactivation.");
        assertions.assertEquals(afterBackground.productName(), expectedProductName,
                "The resumed cart should still contain the configured product.");
        assertions.assertEquals(afterBackground.quantity(), expectedQuantity,
                "The resumed cart should still show the configured quantity.");
        assertions.assertEquals(afterBackground.unitPrice(), expectedUnitPrice,
                "The resumed cart unit price should match configured test data.");
        assertions.assertEquals(MoneyParser.parseAmount(afterBackground.displayedTotal()).compareTo(
                        independentlyCalculatedTotal), 0,
                "The resumed cart total should match the independently calculated expected total.");
        assertions.assertEquals(afterBackground.badgeCount(), expectedCartCount,
                "The resumed cart badge should match the configured count.");
        assertions.assertAll();
    }

    private CartSnapshot readCartSnapshot(CartPage cartPage, String productName) {
        return new CartSnapshot(
                cartPage.getProductName(productName),
                cartPage.getProductQuantity(productName),
                cartPage.getProductPrice(productName),
                cartPage.getDisplayedTotal(),
                cartPage.getCartItemCount());
    }

    private record CartSnapshot(String productName, int quantity, String unitPrice,
                                String displayedTotal, int badgeCount) { }
}
