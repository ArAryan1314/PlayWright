package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/**
 * Page Object for an individual SauceDemo product details page.
 */
public class ProductDetailsPage extends BasePage {

    private final Locator productName;
    private final Locator productDescription;
    private final Locator productPrice;
    private final Locator addToCartButton;
    private final Locator removeButton;
    private final Locator backToProductsButton;

    public ProductDetailsPage(Page page) {
        super(page);
        this.productName = page.locator(".inventory_details_name");
        this.productDescription = page.locator(".inventory_details_desc");
        this.productPrice = page.locator(".inventory_details_price");
        this.addToCartButton = page.locator("#add-to-cart");
        this.removeButton = page.locator("#remove");
        this.backToProductsButton = page.locator("#back-to-products");
    }

    public boolean isOnDetailsPage() {
        return waitForUrlAndVisible("**/inventory-item.html*", productName);
    }

    public String getProductName() {
        return productName.textContent().trim();
    }

    public String getProductDescription() {
        return productDescription.textContent().trim();
    }

    public String getProductPrice() {
        return productPrice.textContent().trim();
    }

    public void addToCart() {
        addToCartButton.click();
    }

    public void removeFromCart() {
        removeButton.click();
    }

    public boolean isRemoveButtonVisible() {
        return isVisibleWithin(removeButton, SHORT_TIMEOUT_MS);
    }

    public ProductsPage backToProducts() {
        backToProductsButton.click();
        page.waitForURL("**/inventory.html");
        return new ProductsPage(page);
    }
}
