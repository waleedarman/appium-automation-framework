package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pages.ProductDetailsPage;
import pages.ProductsPage;
import utils.TestDataReader;

/** Verifies catalog scrolling and navigation to an off-screen product. */
public class ProductsTest extends BaseTest {

    private static final String PRODUCT_DATA_FILE = "products-test-data.properties";

    @Test
    public void scrollsToOffScreenProductAndVerifiesItsDetails() {
        ProductsPage productsPage = new ProductsPage(driver);

        Assert.assertTrue(productsPage.isDisplayed(),
                "The Products page should be displayed when the test starts.");
        Assert.assertEquals(productsPage.getTitle(), "Products",
                "The catalog title should identify the Products page.");

        String targetProduct = TestDataReader.getString(PRODUCT_DATA_FILE, "product.name");
        String expectedPrice = TestDataReader.getString(PRODUCT_DATA_FILE, "product.expected.price");

        Assert.assertFalse(productsPage.isProductVisible(targetProduct),
                "The target product must start outside the visible catalog area.");

        int scrollCount = productsPage.scrollToProduct(targetProduct);
        Assert.assertTrue(scrollCount > 0,
                "The test must perform at least one scroll gesture to reach the target product.");
        Assert.assertTrue(productsPage.isProductVisible(targetProduct),
                "The target product should be visible after scrolling.");

        String catalogPrice = productsPage.getProductPrice(targetProduct);
        productsPage.openProductByName(targetProduct);

        ProductDetailsPage productDetailsPage = new ProductDetailsPage(driver);
        Assert.assertTrue(productDetailsPage.isDisplayed(),
                "Opening the target product should display its details page.");

        String detailsPrice = productDetailsPage.getProductPrice();
        SoftAssert assertions = new SoftAssert();
        assertions.assertEquals(
                productDetailsPage.getProductName(),
                targetProduct,
                "The details page should show the selected product name.");
        assertions.assertEquals(
                detailsPrice,
                catalogPrice,
                "The details price should match the catalog price.");
        assertions.assertEquals(
                detailsPrice,
                expectedPrice,
                "The details price should match the verified external test data.");
        assertions.assertAll();
    }
}

