package tests;

import base.BaseTest;
import models.PaymentDetails;
import models.ShippingAddress;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pages.CartPage;
import pages.CheckoutCompletePage;
import pages.LoginPage;
import pages.PaymentPage;
import pages.ProductDetailsPage;
import pages.ProductsPage;
import pages.ReviewOrderPage;
import pages.ShippingAddressPage;
import utils.MoneyParser;
import utils.TestDataReader;

import java.math.BigDecimal;

/** Exercises the complete authenticated checkout flow for the configured product. */
public class CheckoutTest extends BaseTest {

    private static final String CHECKOUT_DATA_FILE = "checkout-test-data.properties";
    private static final String PRODUCT_DATA_FILE = "products-test-data.properties";
    private static final String CART_DATA_FILE = "cart-test-data.properties";

    @Test
    public void completesCheckoutAndVerifiesOrderReviewAndConfirmation() {
        String productName = TestDataReader.getString(PRODUCT_DATA_FILE, "product.name");
        String expectedProductPrice = TestDataReader.getString(PRODUCT_DATA_FILE, "product.expected.price");
        int expectedQuantity = TestDataReader.getInt(CART_DATA_FILE, "cart.expected.quantity");
        int expectedCartCount = TestDataReader.getInt(CART_DATA_FILE, "cart.expected.count");

        ProductsPage productsPage = new ProductsPage(driver);
        Assert.assertEquals(productsPage.getTitle(), "Products", "Checkout should start on the Products page.");
        Assert.assertEquals(productsPage.getCartItemCount(), 0, "Checkout should start with an empty cart.");

        productsPage.scrollToProduct(productName);
        productsPage.openProductByName(productName);

        ProductDetailsPage productDetailsPage = new ProductDetailsPage(driver);
        Assert.assertTrue(productDetailsPage.isDisplayed(), "The configured product details should be displayed.");
        Assert.assertEquals(productDetailsPage.getProductName(), productName,
                "The selected product should match the configured product.");
        Assert.assertEquals(productDetailsPage.getProductPrice(), expectedProductPrice,
                "The product detail price should match the configured product data.");
        productDetailsPage.setSelectedQuantity(expectedQuantity);
        Assert.assertEquals(productDetailsPage.getSelectedQuantity(), expectedQuantity,
                "The selected quantity should match the configured checkout quantity.");
        productDetailsPage.addSelectedProductToCart();
        Assert.assertEquals(productDetailsPage.getCartItemCount(), expectedCartCount,
                "The cart badge should reflect the configured quantity.");
        productDetailsPage.openCart();

        CartPage cartPage = new CartPage(driver);
        Assert.assertTrue(cartPage.isDisplayed(), "The cart page should be displayed before checkout.");
        Assert.assertEquals(cartPage.getProductName(productName), productName,
                "The cart should contain the selected product.");
        int actualQuantity = cartPage.getProductQuantity(productName);
        Assert.assertEquals(actualQuantity, expectedQuantity,
                "The cart should retain the selected quantity.");
        cartPage.proceedToCheckout();

        LoginPage loginPage = new LoginPage(driver);
        Assert.assertEquals(loginPage.getTitle(), "Login",
                "Checkout should request authentication before collecting shipping information.");
        loginPage.enterUsername(TestDataReader.getString("login.valid.username"));
        loginPage.enterPassword(TestDataReader.getString("login.demo.password"));
        loginPage.submit();

        ShippingAddressPage shippingAddressPage = new ShippingAddressPage(driver);
        Assert.assertTrue(shippingAddressPage.isDisplayed(), "The shipping address form should follow login.");
        ShippingAddress shippingAddress = createShippingAddress();
        shippingAddressPage.enterShippingAddress(shippingAddress);
        shippingAddressPage.continueToPayment();

        PaymentPage paymentPage = new PaymentPage(driver);
        Assert.assertTrue(paymentPage.isDisplayed(), "The payment form should follow shipping information.");
        PaymentDetails paymentDetails = createPaymentDetails();
        paymentPage.enterPaymentDetails(paymentDetails);
        paymentPage.reviewOrder();

        ReviewOrderPage reviewOrderPage = new ReviewOrderPage(driver);
        Assert.assertTrue(reviewOrderPage.isDisplayed(), "The order review page should be displayed.");
        verifyOrderReview(
                reviewOrderPage,
                productName,
                expectedProductPrice,
                expectedQuantity,
                actualQuantity,
                shippingAddress);
        reviewOrderPage.placeOrder();

        CheckoutCompletePage checkoutCompletePage = new CheckoutCompletePage(driver);
        Assert.assertTrue(checkoutCompletePage.isDisplayed(), "The checkout completion page should be displayed.");
        Assert.assertEquals(
                checkoutCompletePage.getConfirmationMessage(),
                TestDataReader.getString(CHECKOUT_DATA_FILE, "checkout.expected.confirmation.message"),
                "The app should show the configured successful order confirmation.");
    }

    private ShippingAddress createShippingAddress() {
        return ShippingAddress.builder()
                .fullName(TestDataReader.getString(CHECKOUT_DATA_FILE, "shipping.full.name"))
                .addressLine1(TestDataReader.getString(CHECKOUT_DATA_FILE, "shipping.address.line1"))
                .addressLine2(TestDataReader.getString(CHECKOUT_DATA_FILE, "shipping.address.line2"))
                .city(TestDataReader.getString(CHECKOUT_DATA_FILE, "shipping.city"))
                .state(TestDataReader.getString(CHECKOUT_DATA_FILE, "shipping.state"))
                .postalCode(TestDataReader.getString(CHECKOUT_DATA_FILE, "shipping.postal.code"))
                .country(TestDataReader.getString(CHECKOUT_DATA_FILE, "shipping.country"))
                .build();
    }

    private PaymentDetails createPaymentDetails() {
        return new PaymentDetails(
                TestDataReader.getString(CHECKOUT_DATA_FILE, "payment.cardholder.name"),
                TestDataReader.getString(CHECKOUT_DATA_FILE, "payment.card.number"),
                TestDataReader.getString(CHECKOUT_DATA_FILE, "payment.expiration.date"),
                TestDataReader.getString(CHECKOUT_DATA_FILE, "payment.security.code"));
    }

    private void verifyOrderReview(
            ReviewOrderPage reviewOrderPage,
            String productName,
            String expectedProductPrice,
            int expectedQuantity,
            int actualQuantity,
            ShippingAddress shippingAddress) {
        String expectedShippingCharge = TestDataReader.getString(
                CHECKOUT_DATA_FILE, "checkout.expected.shipping.charge");
        BigDecimal expectedTotal = MoneyParser.parseAmount(expectedProductPrice)
                .multiply(BigDecimal.valueOf(expectedQuantity))
                .add(MoneyParser.parseAmount(expectedShippingCharge));

        String actualProductPrice = reviewOrderPage.getProductPrice(productName);
        String actualFinalTotal = reviewOrderPage.getDisplayedFinalTotal();
        BigDecimal actualSubtotal = MoneyParser.parseAmount(actualProductPrice)
                .multiply(BigDecimal.valueOf(actualQuantity));
        BigDecimal actualShippingCharge = MoneyParser.parseAmount(actualFinalTotal).subtract(actualSubtotal);

        SoftAssert assertions = new SoftAssert();
        assertions.assertEquals(reviewOrderPage.getProductName(productName), productName,
                "The order review should show the selected product name.");
        assertions.assertEquals(reviewOrderPage.getDisplayedItemCount(), expectedQuantity,
                "The order review should show the configured total item count.");
        assertions.assertEquals(MoneyParser.parseAmount(actualProductPrice).compareTo(
                        MoneyParser.parseAmount(expectedProductPrice)), 0,
                "The reviewed product price should match the configured unit price.");
        assertions.assertEquals(reviewOrderPage.getShippingFullName(), shippingAddress.getFullName(),
                "The reviewed shipping recipient should match the entered address.");
        assertions.assertEquals(reviewOrderPage.getShippingAddressLine1(), shippingAddress.getAddressLine1(),
                "The reviewed street address should match the entered address.");
        assertions.assertEquals(
                reviewOrderPage.getShippingCityAndState(),
                shippingAddress.getCity() + ", " + shippingAddress.getState(),
                "The reviewed city and state should match the entered address.");
        assertions.assertEquals(
                reviewOrderPage.getShippingCountryAndPostalCode(),
                shippingAddress.getCountry() + ", " + shippingAddress.getPostalCode(),
                "The reviewed country and postal code should match the entered address.");
        assertions.assertEquals(actualShippingCharge.compareTo(MoneyParser.parseAmount(expectedShippingCharge)), 0,
                "The final total should include the configured shipping charge above the item subtotal.");
        assertions.assertEquals(MoneyParser.parseAmount(actualFinalTotal).compareTo(expectedTotal), 0,
                "The final total should equal product subtotal plus shipping charge.");
        assertions.assertAll();
    }
}
