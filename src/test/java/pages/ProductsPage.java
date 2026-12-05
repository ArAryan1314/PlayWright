
package pages;

import com.microsoft.playwright.Page;

public class ProductsPage {

    private Page page;

    public ProductsPage(Page page) {
        this.page = page;
    }

    public void addBackpackToCart() {
        page.locator("#add-to-cart-sauce-labs-backpack").click();
    }

    public void openCart() {
        page.locator(".shopping_cart_link").click();
    }
}
