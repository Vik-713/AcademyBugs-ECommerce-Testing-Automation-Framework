package framework.pages;

import framework.base.BasePage;
import framework.listeners.TestListener;
import framework.utilities.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.util.List;

/**
 * Page Object representing the AcademyBugs Shopping Cart page (/my-cart/).
 */
public class CartPage extends BasePage {

    private static final By CART_ROWS = By.cssSelector("tr.ec_cartitem_row");
    private static final By CART_EMPTY_BANNER = By.cssSelector(".ec_cart_empty");
    private static final By CART_ITEM_TITLES = By.cssSelector("tr.ec_cartitem_row a.ec_cartitem_title");
    private static final By CART_SUBTOTAL = By.id("ec_cart_subtotal");
    private static final By CART_SHIPPING = By.id("ec_cart_shipping");
    private static final By CART_GRAND_TOTAL = By.id("ec_cart_total");
    private static final By CHECKOUT_BUTTON = By.cssSelector("a.ec_cart_button_checkout");
    private static final By CONTINUE_SHOPPING_BUTTON = By.cssSelector("a.ec_cart_button_shopping");

    private static final By ROW_TITLE_LINK = By.cssSelector("a.ec_cartitem_title");
    private static final By ROW_UNIT_PRICE = By.cssSelector("td.ec_cartitem_price");
    private static final By ROW_QTY_INPUT = By.cssSelector("input.ec_quantity");
    private static final By ROW_QTY_PLUS_BTN = By.cssSelector("input.ec_plus");
    private static final By ROW_UPDATE_BTN = By.cssSelector("div.ec_cartitem_update_button");
    private static final By ROW_LINE_TOTAL = By.cssSelector("td.ec_cartitem_total");
    private static final By ROW_DELETE_BTN = By.cssSelector("td:first-child > div.ec_cartitem_delete");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage open() {
        navigateTo(ConfigReader.get("base.url") + "my-cart/");
        return waitUntilCartLoaded();
    }

    public CartPage waitUntilCartLoaded() {
        wait.waitForDomAndJQueryReady();
        wait.until(wd -> !wd.findElements(CART_ROWS).isEmpty() || isDisplayed(CART_EMPTY_BANNER));
        return this;
    }

    public boolean isCartEmpty() {
        waitUntilCartLoaded();
        return isDisplayed(CART_EMPTY_BANNER) && driver.findElements(CART_ROWS).isEmpty();
    }

    public int getCartRowCount() {
        waitUntilCartLoaded();
        return driver.findElements(CART_ROWS).size();
    }

    public boolean isProductPresentInCart(String productName) {
        waitUntilCartLoaded();
        List<WebElement> titles = driver.findElements(CART_ITEM_TITLES);
        for (WebElement titleEl : titles) {
            if (titleEl.isDisplayed() && titleEl.getText().trim().equalsIgnoreCase(productName.trim())) {
                return true;
            }
        }
        return false;
    }

    public int getProductQuantity(String productName) {
        WebElement row = findRowByProductName(productName);
        String qtyValue = row.findElement(ROW_QTY_INPUT).getDomProperty("value");
        return Integer.parseInt(qtyValue != null ? qtyValue.trim() : "0");
    }

    public BigDecimal getProductUnitPrice(String productName) {
        WebElement row = findRowByProductName(productName);
        return parseCurrency(row.findElement(ROW_UNIT_PRICE).getText());
    }

    public BigDecimal getProductLineTotal(String productName) {
        WebElement row = findRowByProductName(productName);
        return parseCurrency(row.findElement(ROW_LINE_TOTAL).getText());
    }

    public BigDecimal getSubtotal() {
        return parseCurrency(getText(CART_SUBTOTAL));
    }

    public BigDecimal getShippingCost() {
        return parseCurrency(getText(CART_SHIPPING));
    }

    public BigDecimal getGrandTotal() {
        return parseCurrency(getText(CART_GRAND_TOTAL));
    }

    /**
     * Increments/sets quantity in the product row and clicks UPDATE, waiting for Ajax completion.
     */
    public CartPage updateProductQuantity(String productName, int targetQuantity) {
        BigDecimal initialSubtotal = getSubtotal();
        WebElement row = findRowByProductName(productName);
        WebElement qtyInput = row.findElement(ROW_QTY_INPUT);
        int currentQty = Integer.parseInt(qtyInput.getDomProperty("value").trim());

        if (targetQuantity > currentQty) {
            WebElement plusBtn = row.findElement(ROW_QTY_PLUS_BTN);
            scrollIntoView(plusBtn);
            for (int i = currentQty; i < targetQuantity; i++) {
                plusBtn.click();
            }
        } else if (targetQuantity != currentQty) {
            scrollIntoView(qtyInput);
            qtyInput.clear();
            qtyInput.sendKeys(String.valueOf(targetQuantity));
        }

        WebElement updateBtn = row.findElement(ROW_UPDATE_BTN);
        scrollIntoView(updateBtn);
        updateBtn.click();

        waitForCartUpdateResult(productName, targetQuantity, initialSubtotal);
        TestListener.logStep("Attempted cart quantity update to " + targetQuantity + " for " + productName + ".");
        return this;
    }

    public CartPage removeProduct(String productName) {
        WebElement row = findRowByProductName(productName);
        WebElement deleteBtn = row.findElement(ROW_DELETE_BTN);
        scrollIntoView(deleteBtn);
        deleteBtn.click();

        wait.until(wd -> !isProductStillPresentInDom(productName) || isDisplayed(CART_EMPTY_BANNER));
        TestListener.logStep("Removed product from cart: " + productName);
        return this;
    }

    public boolean isCheckoutButtonDisplayed() {
        return isDisplayed(CHECKOUT_BUTTON);
    }

    public CheckoutPage proceedToCheckout() {
        click(CHECKOUT_BUTTON);
        wait.waitForUrlContains("ec_page=checkout_info");
        wait.waitForDomAndJQueryReady();
        suppressAndDismissOverlays();
        TestListener.logStep("Navigated to Checkout Details page.");
        return new CheckoutPage(driver);
    }

    public HomePage continueShopping() {
        click(CONTINUE_SHOPPING_BUTTON);
        wait.waitForDomAndJQueryReady();
        return new HomePage(driver);
    }

    private WebElement findRowByProductName(String productName) {
        waitUntilCartLoaded();
        List<WebElement> rows = driver.findElements(CART_ROWS);
        for (WebElement row : rows) {
            List<WebElement> titleEls = row.findElements(ROW_TITLE_LINK);
            if (!titleEls.isEmpty() && titleEls.get(0).getText().trim().equalsIgnoreCase(productName.trim())) {
                return row;
            }
        }
        throw new IllegalStateException("Product '" + productName + "' was not found in the shopping cart.");
    }

    private boolean isProductStillPresentInDom(String productName) {
        List<WebElement> titles = driver.findElements(CART_ITEM_TITLES);
        for (WebElement title : titles) {
            if (title.isDisplayed() && title.getText().trim().equalsIgnoreCase(productName.trim())) {
                return true;
            }
        }
        return false;
    }

    private void waitForCartUpdateResult(String productName, int targetQuantity, BigDecimal initialSubtotal) {
        if (driver instanceof JavascriptExecutor js) {
            wait.untilShort(10, wd -> Boolean.TRUE.equals(
                    js.executeScript("return typeof window.jQuery !== 'function' || window.jQuery.active === 0;")));
        }
        try {
            wait.untilShort(5, wd -> {
                if (isBugPopupDisplayed()) {
                    return true;
                }
                if (getSubtotal().compareTo(initialSubtotal) != 0) {
                    return true;
                }
                return getProductQuantity(productName) != targetQuantity;
            });
        } catch (Exception ignored) {
            // Proceed to let test assertions inspect exact post-update DOM state
        }
    }
}
