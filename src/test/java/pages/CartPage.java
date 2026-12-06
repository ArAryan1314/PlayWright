package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.util.List;

/**
 * Page Object for the SauceDemo shopping cart page.
 */
public class CartPage extends BasePage {

    private final Locator cartList;
    private final Locator cartItems;
    private final Locator cartItemNames;
    private final Locator continueShoppingButton;
    private final Locator checkoutButton;

    public CartPage(Page page) {
        super(page);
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
        Locator exactItem = cartItemNames.getByText(productName, new Locator.GetByTextOptions().setExact(true));
        return isVisibleWithin(exactItem, SHORT_TIMEOUT_MS);
    }

    public String getProductPrice(String productName) {
        return exactItemCard(".cart_item", productName)
                .locator(".inventory_item_price")
                .textContent()
                .trim();
    }

    public int getProductQuantity(String productName) {
        String qty = exactItemCard(".cart_item", productName)
                .locator(".cart_quantity")
                .textContent()
                .trim();
        return Integer.parseInt(qty);
    }

    public void removeProduct(String productName) {
        Locator cartItem = exactItemCard(".cart_item", productName);
        cartItem.locator("button:has-text('Remove')").click();
        cartItem.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
    }

    public void continueShopping() {
        continueShoppingButton.click();
        page.waitForURL("**/inventory.html");
    }

    public CheckoutPage clickCheckout() {
        checkoutButton.click();
        page.waitForURL("**/checkout-step-one.html");
        return new CheckoutPage(page);
    }
}
