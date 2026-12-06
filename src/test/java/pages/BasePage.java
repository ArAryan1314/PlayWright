package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;

/**
 * Shared Playwright helpers and global navigation actions for SauceDemo Page Objects.
 */
public abstract class BasePage {

    protected static final double SHORT_TIMEOUT_MS = 5000;

    protected final Page page;

    protected BasePage(Page page) {
        this.page = page;
    }

    protected boolean waitForUrlAndVisible(String urlPattern, Locator target) {
        try {
            page.waitForURL(urlPattern, new Page.WaitForURLOptions().setTimeout(SHORT_TIMEOUT_MS));
            target.waitFor(new Locator.WaitForOptions().setTimeout(SHORT_TIMEOUT_MS));
            return target.isVisible();
        } catch (PlaywrightException e) {
            return false;
        }
    }

    protected boolean isVisibleWithin(Locator locator, double timeoutMs) {
        try {
            locator.waitFor(new Locator.WaitForOptions().setTimeout(timeoutMs));
            return locator.isVisible();
        } catch (PlaywrightException e) {
            return false;
        }
    }

    protected Locator exactItemCard(String containerSelector, String productName) {
        Locator exactTitle = page.locator(".inventory_item_name")
                .getByText(productName, new Locator.GetByTextOptions().setExact(true));
        return page.locator(containerSelector)
                .filter(new Locator.FilterOptions().setHas(exactTitle));
    }

    public void logout() {
        page.locator("#react-burger-menu-btn").click();
        Locator logoutLink = page.locator("#logout_sidebar_link");
        logoutLink.waitFor(new Locator.WaitForOptions().setTimeout(SHORT_TIMEOUT_MS));
        logoutLink.click();
        page.waitForURL("**/", new Page.WaitForURLOptions().setTimeout(SHORT_TIMEOUT_MS));
    }
}
