package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.List;

/**
 * Page Object covering SauceDemo checkout steps: customer information, overview, and completion.
 */
public class CheckoutPage extends BasePage {

    private final Locator firstNameInput;
    private final Locator lastNameInput;
    private final Locator postalCodeInput;
    private final Locator continueButton;
    private final Locator cancelButton;
    private final Locator errorBanner;
    private final Locator overviewItemNames;
    private final Locator subtotalLabel;
    private final Locator taxLabel;
    private final Locator totalLabel;
    private final Locator finishButton;
    private final Locator completeHeader;
    private final Locator completeText;
    private final Locator backHomeButton;

    public CheckoutPage(Page page) {
        super(page);
        this.firstNameInput = page.locator("#first-name");
        this.lastNameInput = page.locator("#last-name");
        this.postalCodeInput = page.locator("#postal-code");
        this.continueButton = page.locator("#continue");
        this.cancelButton = page.locator("#cancel");
        this.errorBanner = page.locator("[data-test='error']");
        this.overviewItemNames = page.locator(".cart_item .inventory_item_name");
        this.subtotalLabel = page.locator(".summary_subtotal_label");
        this.taxLabel = page.locator(".summary_tax_label");
        this.totalLabel = page.locator(".summary_total_label");
        this.finishButton = page.locator("#finish");
        this.completeHeader = page.locator(".complete-header");
        this.completeText = page.locator(".complete-text");
        this.backHomeButton = page.locator("#back-to-products");
    }

    public boolean isOnStepOne() {
        return waitForUrlAndVisible("**/checkout-step-one.html", firstNameInput);
    }

    public void fillCustomerInformation(String firstName, String lastName, String postalCode) {
        firstNameInput.fill(firstName);
        lastNameInput.fill(lastName);
        postalCodeInput.fill(postalCode);
    }

    public void clickContinue() {
        continueButton.click();
    }

    public void proceedToOverview(String firstName, String lastName, String postalCode) {
        fillCustomerInformation(firstName, lastName, postalCode);
        clickContinue();
        page.waitForURL("**/checkout-step-two.html");
    }

    public boolean isErrorVisible() {
        return isVisibleWithin(errorBanner, SHORT_TIMEOUT_MS);
    }

    public String getErrorMessage() {
        return errorBanner.textContent().trim();
    }

    public boolean isOnStepTwo() {
        return waitForUrlAndVisible("**/checkout-step-two.html", finishButton);
    }

    public List<String> getOverviewItemNames() {
        page.locator(".cart_list").waitFor();
        return overviewItemNames.allTextContents();
    }

    public double getItemSubtotal() {
        return parseAmount(subtotalLabel.textContent());
    }

    public double getTaxAmount() {
        return parseAmount(taxLabel.textContent());
    }

    public double getTotalAmount() {
        return parseAmount(totalLabel.textContent());
    }

    public void clickFinish() {
        finishButton.click();
        page.waitForURL("**/checkout-complete.html");
    }

    public void clickCancelToInventory() {
        cancelButton.click();
        page.waitForURL("**/inventory.html");
    }

    public boolean isOrderComplete() {
        return waitForUrlAndVisible("**/checkout-complete.html", completeHeader);
    }

    public String getConfirmationHeader() {
        return completeHeader.textContent().trim();
    }

    public String getConfirmationText() {
        return completeText.textContent().trim();
    }

    public ProductsPage clickBackHome() {
        backHomeButton.click();
        page.waitForURL("**/inventory.html");
        return new ProductsPage(page);
    }

    private double parseAmount(String labelText) {
        int dollarIndex = labelText.lastIndexOf('$');
        if (dollarIndex < 0) {
            throw new IllegalStateException("Expected currency amount in label: " + labelText);
        }
        return Double.parseDouble(labelText.substring(dollarIndex + 1).trim());
    }
}
