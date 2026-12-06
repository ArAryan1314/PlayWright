package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.ProductDetailsPage;
import pages.ProductsPage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Automated UI tests for SauceDemo product catalog, sorting, and product details pages.
 */
public class ProductsTest extends BaseTest {

    @Test
    public void catalogDisplaysAllSixProducts() {
        LoginPage loginPage = new LoginPage(page);
        ProductsPage productsPage = new ProductsPage(page);

        loginPage.loginAsStandardUser();

        Assert.assertTrue(productsPage.isOnProductsPage());
        Assert.assertEquals(productsPage.getProductCount(), 6, "Expected 6 catalog products");
        logger.info("Verified catalog displays 6 products");
    }

    @Test
    public void sortProductsByNameDescending() {
        LoginPage loginPage = new LoginPage(page);
        ProductsPage productsPage = new ProductsPage(page);

        loginPage.loginAsStandardUser();
        productsPage.sortBy("za");

        List<String> actualNames = productsPage.getProductNames();
        List<String> expectedSorted = new ArrayList<>(actualNames);
        expectedSorted.sort(Collections.reverseOrder());

        Assert.assertEquals(actualNames, expectedSorted, "Expected products sorted Z to A");
        logger.info("Verified Z-A product sorting: {}", actualNames);
    }

    @Test
    public void sortProductsByPriceLowToHigh() {
        LoginPage loginPage = new LoginPage(page);
        ProductsPage productsPage = new ProductsPage(page);

        loginPage.loginAsStandardUser();
        productsPage.sortBy("lohi");

        List<Double> actualPrices = productsPage.getProductPrices();
        List<Double> expectedSorted = new ArrayList<>(actualPrices);
        Collections.sort(expectedSorted);

        Assert.assertEquals(actualPrices, expectedSorted, "Expected products sorted low to high price");
        Assert.assertEquals(actualPrices.get(0), 7.99);
        logger.info("Verified low-to-high price sorting: {}", actualPrices);
    }

    @Test
    public void sortProductsByPriceHighToLow() {
        LoginPage loginPage = new LoginPage(page);
        ProductsPage productsPage = new ProductsPage(page);

        loginPage.loginAsStandardUser();
        productsPage.sortBy("hilo");

        List<Double> actualPrices = productsPage.getProductPrices();
        List<Double> expectedSorted = new ArrayList<>(actualPrices);
        expectedSorted.sort(Collections.reverseOrder());

        Assert.assertEquals(actualPrices, expectedSorted, "Expected products sorted high to low price");
        Assert.assertEquals(actualPrices.get(0), 49.99);
        logger.info("Verified high-to-low price sorting: {}", actualPrices);
    }

    @Test
    public void removeProductFromCatalogPage() {
        LoginPage loginPage = new LoginPage(page);
        ProductsPage productsPage = new ProductsPage(page);

        loginPage.loginAsStandardUser();
        productsPage.addProductToCart("Sauce Labs Onesie");
        Assert.assertEquals(productsPage.getCartBadgeCount(), 1);

        productsPage.removeProductFromCatalog("Sauce Labs Onesie");
        Assert.assertEquals(productsPage.getCartBadgeCount(), 0, "Expected cart badge to clear after removal");
        logger.info("Verified removing product directly from catalog page");
    }

    @Test
    public void viewProductDetailsAndAddToCart() {
        LoginPage loginPage = new LoginPage(page);
        ProductsPage productsPage = new ProductsPage(page);

        loginPage.loginAsStandardUser();
        ProductDetailsPage detailsPage = productsPage.openProductDetails("Sauce Labs Fleece Jacket");

        Assert.assertTrue(detailsPage.isOnDetailsPage(), "Expected product details page to open");
        Assert.assertEquals(detailsPage.getProductName(), "Sauce Labs Fleece Jacket");
        Assert.assertEquals(detailsPage.getProductPrice(), "$49.99");
        Assert.assertFalse(detailsPage.getProductDescription().isEmpty());

        detailsPage.addToCart();
        Assert.assertTrue(detailsPage.isRemoveButtonVisible(), "Expected Remove button after adding from details page");

        ProductsPage returnedPage = detailsPage.backToProducts();
        Assert.assertTrue(returnedPage.isOnProductsPage());
        Assert.assertEquals(returnedPage.getCartBadgeCount(), 1);
        logger.info("Verified product details page add-to-cart and back navigation");
    }
}
