package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.CheckoutPage;
import pages.LoginPage;
import pages.ProductsPage;

import java.util.List;

/**
 * Automated end-to-end UI tests for SauceDemo checkout workflows and form validation.
 */
public class CheckoutTest extends BaseTest {

    @Test
    public void completeEndToEndPurchase() {
        LoginPage loginPage = new LoginPage(page);
        ProductsPage productsPage = new ProductsPage(page);
        CartPage cartPage = new CartPage(page);

        loginPage.loginAsStandardUser();
        productsPage.addProductToCart("Sauce Labs Backpack");
        productsPage.addProductToCart("Sauce Labs Bike Light");
        productsPage.openCart();

        CheckoutPage checkoutPage = cartPage.clickCheckout();
        Assert.assertTrue(checkoutPage.isOnStepOne(), "Expected checkout step one page");

        checkoutPage.proceedToOverview("Harshini", "QA", "500001");
        Assert.assertTrue(checkoutPage.isOnStepTwo(), "Expected checkout overview page");

        List<String> overviewItems = checkoutPage.getOverviewItemNames();
        Assert.assertTrue(overviewItems.contains("Sauce Labs Backpack"));
        Assert.assertTrue(overviewItems.contains("Sauce Labs Bike Light"));

        double subtotal = checkoutPage.getItemSubtotal();
        double tax = checkoutPage.getTaxAmount();
        double total = checkoutPage.getTotalAmount();
        Assert.assertEquals(subtotal, 39.98, 0.01);
        Assert.assertEquals(total, subtotal + tax, 0.01, "Expected total to equal subtotal + tax");

        checkoutPage.clickFinish();
        Assert.assertTrue(checkoutPage.isOrderComplete(), "Expected order completion page");
        Assert.assertEquals(checkoutPage.getConfirmationHeader(), "Thank you for your order!");
        Assert.assertFalse(checkoutPage.getConfirmationText().isEmpty());

        ProductsPage homePage = checkoutPage.clickBackHome();
        Assert.assertTrue(homePage.isOnProductsPage());
        Assert.assertEquals(homePage.getCartBadgeCount(), 0, "Expected cart to be empty after purchase");
        logger.info("End-to-end checkout test completed successfully");
    }

    @DataProvider(name = "checkoutMissingFields")
    public Object[][] checkoutMissingFieldsProvider() {
        return new Object[][] {
                {"", "QA", "500001", "Error: First Name is required"},
                {"Harshini", "", "500001", "Error: Last Name is required"},
                {"Harshini", "QA", "", "Error: Postal Code is required"}
        };
    }

    @Test(dataProvider = "checkoutMissingFields")
    public void checkoutValidationErrors(String firstName, String lastName, String postalCode, String expectedError) {
        LoginPage loginPage = new LoginPage(page);
        ProductsPage productsPage = new ProductsPage(page);
        CartPage cartPage = new CartPage(page);

        loginPage.loginAsStandardUser();
        productsPage.addProductToCart("Sauce Labs Backpack");
        productsPage.openCart();

        CheckoutPage checkoutPage = cartPage.clickCheckout();
        checkoutPage.fillCustomerInformation(firstName, lastName, postalCode);
        checkoutPage.clickContinue();

        Assert.assertTrue(checkoutPage.isErrorVisible(), "Expected validation error banner on checkout step one");
        Assert.assertEquals(checkoutPage.getErrorMessage(), expectedError);
    }

    @Test
    public void cancelCheckoutFromOverview() {
        LoginPage loginPage = new LoginPage(page);
        ProductsPage productsPage = new ProductsPage(page);
        CartPage cartPage = new CartPage(page);

        loginPage.loginAsStandardUser();
        productsPage.addProductToCart("Sauce Labs Bolt T-Shirt");
        productsPage.openCart();

        CheckoutPage checkoutPage = cartPage.clickCheckout();
        checkoutPage.proceedToOverview("Harshini", "QA", "500001");
        Assert.assertTrue(checkoutPage.isOnStepTwo());

        checkoutPage.clickCancelToInventory();
        Assert.assertTrue(productsPage.isOnProductsPage());
        Assert.assertEquals(productsPage.getCartBadgeCount(), 1, "Expected cart item to remain after canceling checkout");
        logger.info("Cancel checkout from overview test passed");
    }
}
