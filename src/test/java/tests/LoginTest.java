
package tests;

import base.BaseTest;
import pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test
    public void validLogin() {

        LoginPage loginPage = new LoginPage(page);

        loginPage.openLoginPage();
        loginPage.login("standard_user", "secret_sauce");

        Assert.assertTrue(page.url().contains("inventory.html"));

        System.out.println("Valid login successful");
    }

    @Test
    public void invalidLogin() {

        LoginPage loginPage = new LoginPage(page);

        loginPage.openLoginPage();
        loginPage.login("wrong_user", "wrong_password");

        String errorMessage = page.locator("[data-test='error']").textContent();

        Assert.assertTrue(errorMessage.contains("Username and password do not match"));

        System.out.println("Invalid login test passed");
    }
}
