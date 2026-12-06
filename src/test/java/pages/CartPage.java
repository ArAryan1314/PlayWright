package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.util.List;

/**
 * Page Object for the SauceDemo shopping cart page.
 */
public class CartPage {

    private final Page page;
    private final Locator cartList;
    private final Locator cartItems;
    private final Locator cartItemNames;
    private final Locator continueShoppingButton;
    private final Locator checkoutButton;

    public CartPage(Page page) {
        this.page = page;
        this.cartList = page.locator(".cart_list");
        this.cartItems = page.locator(".cart_item");
        this.cartItemNames = page.locator(".cart_item .inventory_item_name");
        this.continueShoppingButton = page.locator("#continue-shopping");
        this.checkoutButton = page.locator("#checkout");
    }

    public String getProductName() {
        return cartItemNames.first().textContent();
    }

    public List<String> getProductNames() {
        cartList.waitFor();
        return cartItemNames.allTextContents();
    }

    public int getCartItemCount() {
        cartList.waitFor();
        return cartItems.count();
    }

    public boolean isProductInCart(String productName) {
        try {
            cartItemNames.getByText(productName, new Locator.GetByTextOptions().setExact(true))
                    .waitFor(new Locator.WaitForOptions().setTimeout(5000));
            return true;
        } catch (PlaywrightException e) {
            return false;
        }
    }

    public void removeProduct(String productName) {
        Locator exactTitle = page.locator(".inventory_item_name")
                .getByText(productName, new Locator.GetByTextOptions().setExact(true));
        Locator cartItem = cartItems.filter(new Locator.FilterOptions().setHas(exactTitle));
        cartItem.locator("button:has-text('Remove')").click();
        cartItem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
    }

    public void continueShopping() {
        continueShoppingButton.click();
        page.waitForURL("**/inventory.html");
    }

    public void clickCheckout() {
        checkoutButton.click();
        page.waitForURL("**/checkout-step-one.html");
    }
}
