
package pages;

import com.microsoft.playwright.Page;

public class CartPage {

    private Page page;

    public CartPage(Page page) {
        this.page = page;
    }

    public String getProductName() {
        return page.locator(".inventory_item_name").textContent();
    }
}
