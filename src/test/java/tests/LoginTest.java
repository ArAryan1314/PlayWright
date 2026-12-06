package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.ProductsPage;

/**
 * Automated UI tests for SauceDemo authentication and session scenarios.
 */
public class LoginTest extends BaseTest {

    @Test
    public void validLogin() {
        LoginPage loginPage = new LoginPage(page);
        ProductsPage productsPage = new ProductsPage(page);

        loginPage.openLoginPage();
        loginPage.login("standard_user", "secret_sauce");

        Assert.assertTrue(productsPage.isOnProductsPage(), "Expected user to land on inventory page");
        Assert.assertEquals(productsPage.getPageTitle(), "Products");
        logger.info("Valid login successful");
    }

    @Test
    public void invalidLogin() {
        LoginPage loginPage = new LoginPage(page);

        loginPage.openLoginPage();
        loginPage.login("wrong_user", "wrong_password");

        Assert.assertTrue(loginPage.isErrorVisible(), "Expected error banner for invalid credentials");
        Assert.assertTrue(
                loginPage.getErrorMessage().contains("Username and password do not match"),
                "Unexpected error message: " + loginPage.getErrorMessage());
        logger.info("Invalid login test passed");
    }

    @Test
    public void lockedOutUserLogin() {
        LoginPage loginPage = new LoginPage(page);

        loginPage.openLoginPage();
        loginPage.login("locked_out_user", "secret_sauce");

        Assert.assertTrue(loginPage.isErrorVisible(), "Expected error banner for locked out user");
        Assert.assertTrue(
                loginPage.getErrorMessage().contains("Sorry, this user has been locked out"),
                "Unexpected error message: " + loginPage.getErrorMessage());
        logger.info("Locked out user login test passed");
    }

    @Test
    public void emptyCredentialsLogin() {
        LoginPage loginPage = new LoginPage(page);

        loginPage.openLoginPage();
        loginPage.clickLogin();

        Assert.assertTrue(loginPage.isErrorVisible(), "Expected error banner when submitting empty credentials");
        Assert.assertTrue(
                loginPage.getErrorMessage().contains("Username is required"),
                "Unexpected error message: " + loginPage.getErrorMessage());
        logger.info("Empty credentials login test passed");
    }

    @Test
    public void missingPasswordLogin() {
        LoginPage loginPage = new LoginPage(page);

        loginPage.openLoginPage();
        loginPage.login("standard_user", "");

        Assert.assertTrue(loginPage.isErrorVisible(), "Expected error banner when password is missing");
        Assert.assertTrue(
                loginPage.getErrorMessage().contains("Password is required"),
                "Unexpected error message: " + loginPage.getErrorMessage());
        logger.info("Missing password login test passed");
    }

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentialsProvider() {
        return new Object[][] {
                {"", "secret_sauce", "Username is required"},
                {"standard_user", "", "Password is required"},
                {"locked_out_user", "secret_sauce", "Sorry, this user has been locked out"},
                {"unknown_user", "bad_pass", "Username and password do not match"}
        };
    }

    @Test(dataProvider = "invalidCredentials")
    public void dataDrivenLoginErrors(String username, String password, String expectedErrorSubstring) {
        LoginPage loginPage = new LoginPage(page);

        loginPage.openLoginPage();
        loginPage.login(username, password);

        Assert.assertTrue(loginPage.isErrorVisible());
        Assert.assertTrue(
                loginPage.getErrorMessage().contains(expectedErrorSubstring),
                "Expected error containing '" + expectedErrorSubstring + "' but got: " + loginPage.getErrorMessage());
    }

    @Test
    public void dismissLoginError() {
        LoginPage loginPage = new LoginPage(page);

        loginPage.openLoginPage();
        loginPage.login("wrong_user", "wrong_password");
        Assert.assertTrue(loginPage.isErrorVisible());

        loginPage.dismissError();
        Assert.assertFalse(loginPage.isErrorVisible(), "Expected error banner to disappear after dismiss");
        logger.info("Dismiss login error banner test passed");
    }

    @Test
    public void logoutRedirectsToLogin() {
        LoginPage loginPage = new LoginPage(page);
        ProductsPage productsPage = new ProductsPage(page);

        loginPage.loginAsStandardUser();
        Assert.assertTrue(productsPage.isOnProductsPage());

        productsPage.logout();
        Assert.assertTrue(loginPage.isOnLoginPage(), "Expected logout to return user to login page");
        logger.info("Logout redirect test passed");
    }
}
