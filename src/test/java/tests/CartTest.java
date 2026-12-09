package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pages.CartPage;
import pages.ProductDetailsPage;
import pages.ProductsPage;
import utils.MoneyParser;
import utils.TestDataReader;

import java.math.BigDecimal;

/** Verifies adding a configured catalog product and its values in the cart. */
public class CartTest extends BaseTest {

    private static final String CART_DATA_FILE = "cart-test-data.properties";
    private static final String PRODUCT_DATA_FILE = "products-test-data.properties";

    @Test
    public void addsConfiguredProductAndVerifiesCartContentsAndTotal() {
        ProductsPage productsPage = new ProductsPage(driver);
        Assert.assertEquals(productsPage.getTitle(), "Products",
                "The Products page should be displayed at test start.");
        Assert.assertEquals(productsPage.getCartItemCount(), 0, "The cart should start empty for this test.");

        String expectedProductName = TestDataReader.getString(PRODUCT_DATA_FILE, "product.name");
        String expectedProductPrice = TestDataReader.getString(PRODUCT_DATA_FILE, "product.expected.price");
        int expectedQuantity = TestDataReader.getInt(CART_DATA_FILE, "cart.expected.quantity");
        int expectedCartCount = TestDataReader.getInt(CART_DATA_FILE, "cart.expected.count");
        Assert.assertTrue(expectedQuantity > 0, "Configured cart quantity must be greater than zero.");
        Assert.assertTrue(expectedCartCount > 0, "Configured cart count must be greater than zero.");

        productsPage.scrollToProduct(expectedProductName);
        productsPage.openProductByName(expectedProductName);

        ProductDetailsPage productDetailsPage = new ProductDetailsPage(driver);
        Assert.assertTrue(productDetailsPage.isDisplayed(), "The selected product details should be displayed.");
        Assert.assertEquals(
                productDetailsPage.getProductName(), expectedProductName,
                "The details page should show the configured product.");
        Assert.assertEquals(
                productDetailsPage.getProductPrice(), expectedProductPrice,
                "The details page price should match the configured product data.");

        productDetailsPage.setSelectedQuantity(expectedQuantity);
        Assert.assertEquals(
                productDetailsPage.getSelectedQuantity(), expectedQuantity,
                "The selected product quantity should match the configured cart quantity.");
        productDetailsPage.addSelectedProductToCart();
        Assert.assertEquals(
                productDetailsPage.getCartItemCount(), expectedCartCount,
                "The cart badge should show the configured item count after adding the product.");
        productDetailsPage.openCart();

        CartPage cartPage = new CartPage(driver);
        Assert.assertTrue(cartPage.isDisplayed(), "The cart page should be displayed after opening the cart.");

        String actualProductName = cartPage.getProductName(expectedProductName);
        int actualQuantity = cartPage.getProductQuantity(expectedProductName);
        String actualProductPrice = cartPage.getProductPrice(expectedProductName);
        String actualDisplayedTotal = cartPage.getDisplayedTotal();
        BigDecimal expectedTotal = MoneyParser.parseAmount(expectedProductPrice)
                .multiply(BigDecimal.valueOf(expectedQuantity));
        BigDecimal actualTotal = MoneyParser.parseAmount(actualDisplayedTotal);

        SoftAssert assertions = new SoftAssert();
        assertions.assertEquals(actualProductName, expectedProductName,
                "The cart should contain the configured product.");
        assertions.assertEquals(actualQuantity, expectedQuantity,
                "The cart should show the configured product quantity.");
        assertions.assertEquals(actualProductPrice, expectedProductPrice,
                "The cart item price should match the configured product price.");
        assertions.assertEquals(actualTotal.compareTo(expectedTotal), 0,
                "The displayed cart total should equal the configured unit price multiplied by quantity.");
        assertions.assertAll();
    }
}
