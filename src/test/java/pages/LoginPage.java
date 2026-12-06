package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import config.ConfigReader;

/**
 * Page Object for the SauceDemo login page.
 */
public class LoginPage extends BasePage {

    private final Locator usernameInput;
    private final Locator passwordInput;
    private final Locator loginButton;
    private final Locator errorBanner;
    private final Locator errorDismissButton;

    public LoginPage(Page page) {
        super(page);
        this.usernameInput = page.locator("#user-name");
        this.passwordInput = page.locator("#password");
        this.loginButton = page.locator("#login-button");
        this.errorBanner = page.locator("[data-test='error']");
        this.errorDismissButton = page.locator("[data-test='error-button']");
    }

    public void openLoginPage() {
        page.navigate(ConfigReader.getBaseUrl());
    }

    public void enterUsername(String username) {
        usernameInput.fill(username);
    }

    public void enterPassword(String password) {
        passwordInput.fill(password);
    }

    public void clickLogin() {
        loginButton.click();
    }

    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public void loginAsStandardUser() {
        openLoginPage();
        login("standard_user", "secret_sauce");
    }

    public boolean isErrorVisible() {
        return isVisibleWithin(errorBanner, SHORT_TIMEOUT_MS);
    }

    public String getErrorMessage() {
        return errorBanner.textContent();
    }

    public void dismissError() {
        errorDismissButton.click();
    }

    public boolean isOnLoginPage() {
        return isVisibleWithin(loginButton, SHORT_TIMEOUT_MS);
    }
}
