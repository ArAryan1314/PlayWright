package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.List;

/**
 * Page Object for the SauceDemo inventory/products catalog page.
 */
public class ProductsPage extends BasePage {

    private final Locator pageTitle;
    private final Locator inventoryList;
    private final Locator inventoryItems;
    private final Locator itemNames;
    private final Locator itemPrices;
    private final Locator sortSelect;
    private final Locator cartLink;
    private final Locator cartBadge;

    public ProductsPage(Page page) {
        super(page);
        this.pageTitle = page.locator("[data-test='title']");
        this.inventoryList = page.locator(".inventory_list");
        this.inventoryItems = page.locator(".inventory_item");
        this.itemNames = page.locator(".inventory_item_name");
        this.itemPrices = page.locator(".inventory_item_price");
        this.sortSelect = page.locator("[data-test='product-sort-container']");
        this.cartLink = page.locator(".shopping_cart_link");
        this.cartBadge = page.locator("[data-test='shopping-cart-badge']");
    }

    public boolean isOnProductsPage() {
        return waitForUrlAndVisible("**/inventory.html", pageTitle);
    }

    public String getPageTitle() {
        return pageTitle.textContent();
    }

    public int getProductCount() {
        inventoryList.waitFor();
        return inventoryItems.count();
    }

    public List<String> getProductNames() {
        inventoryList.waitFor();
        return itemNames.allTextContents();
    }

    public List<Double> getProductPrices() {
        inventoryList.waitFor();
        return itemPrices.allTextContents().stream()
                .map(price -> Double.parseDouble(price.replace("$", "").trim()))
                .toList();
    }

    public void sortBy(String optionValue) {
        sortSelect.selectOption(optionValue);
    }

    public void addBackpackToCart() {
        page.locator("#add-to-cart-sauce-labs-backpack").click();
    }

    public void addProductToCart(String productName) {
        exactItemCard(".inventory_item", productName)
                .locator("button:has-text('Add to cart')")
                .click();
    }

    public void removeProductFromCatalog(String productName) {
        exactItemCard(".inventory_item", productName)
                .locator("button:has-text('Remove')")
                .click();
    }

    public ProductDetailsPage openProductDetails(String productName) {
        itemNames.getByText(productName, new Locator.GetByTextOptions().setExact(true)).click();
        page.waitForURL("**/inventory-item.html*");
        return new ProductDetailsPage(page);
    }

    public int getCartBadgeCount() {
        if (!cartBadge.isVisible()) {
            return 0;
        }
        return Integer.parseInt(cartBadge.textContent().trim());
    }

    public void openCart() {
        cartLink.click();
        page.waitForURL("**/cart.html");
        page.locator(".cart_list").waitFor();
    }
}
