package framework.pages;

import framework.base.BasePage;
import framework.listeners.TestListener;
import framework.utilities.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object representing an AcademyBugs WP EasyCart Product Detail page (/store/<slug>/).
 * All right-column locators are scoped under .ec_details_right to bypass hidden mobile nodes.
 */
public class ProductPage extends BasePage {

    private static final By PRODUCT_TITLE = By.cssSelector(".ec_details_right h1.ec_details_title");
    private static final By PRODUCT_PRICE = By.cssSelector(".ec_details_right .ec_details_price span.ec_product_price");
    private static final By PRODUCT_SALE_PRICE = By.cssSelector(".ec_details_right .ec_details_price span.ec_product_sale_price");
    private static final By PRODUCT_MODEL_NUMBER = By.cssSelector(".ec_details_right .ec_details_model_number");
    private static final By PRODUCT_STOCK_TOTAL = By.cssSelector(".ec_details_right .ec_details_stock_total");
    private static final By PRODUCT_SHORT_DESC = By.cssSelector(".ec_details_right .ec_details_description");
    private static final By PRODUCT_TAB_DESC = By.cssSelector(".ec_details_description_content");
    private static final By MAIN_IMAGE = By.cssSelector(".ec_details_main_image img");
    private static final By QUANTITY_INPUT = By.cssSelector(".ec_details_right .ec_details_quantity input.ec_quantity");
    private static final By QUANTITY_PLUS_BTN = By.cssSelector(".ec_details_right .ec_details_quantity input.ec_plus");
    private static final By ADD_TO_CART_BTN = By.cssSelector(".ec_details_right .ec_details_add_to_cart input[type='submit']");

    private static final By OPTION_LABEL = By.cssSelector(".ec_details_right .ec_details_option_label");
    private static final By SWATCH_ITEMS = By.cssSelector(".ec_details_right ul.ec_details_swatches > li.ec_details_swatch");
    private static final By SELECTED_SWATCH_IMG = By.cssSelector(".ec_details_right ul.ec_details_swatches > li.ec_details_swatch.ec_selected img");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public ProductPage openProductBySlug(String slug) {
        navigateTo(ConfigReader.get("base.url") + "store/" + slug + "/");
        waitVisible(PRODUCT_TITLE);
        TestListener.logStep("Opened product details page: /store/" + slug + "/");
        return this;
    }

    public boolean isProductDetailsDisplayed() {
        return isDisplayed(PRODUCT_TITLE) && isDisplayed(ADD_TO_CART_BTN);
    }

    public String getProductTitle() {
        return getText(PRODUCT_TITLE);
    }

    public String getDisplayedPriceText() {
        if (isDisplayed(PRODUCT_SALE_PRICE)) {
            return getText(PRODUCT_SALE_PRICE);
        }
        return getText(PRODUCT_PRICE);
    }

    public BigDecimal getPriceValue() {
        return parseCurrency(getDisplayedPriceText());
    }

    public String getModelNumberText() {
        return getText(PRODUCT_MODEL_NUMBER);
    }

    public String getStockText() {
        return getText(PRODUCT_STOCK_TOTAL);
    }

    public String getDescriptionText() {
        if (isDisplayed(PRODUCT_SHORT_DESC)) {
            return getText(PRODUCT_SHORT_DESC);
        }
        return getText(PRODUCT_TAB_DESC);
    }

    public boolean isMainImageLoaded() {
        WebElement image = waitVisible(MAIN_IMAGE);
        if (driver instanceof JavascriptExecutor js) {
            Object loaded = js.executeScript(
                    "return arguments[0].complete && arguments[0].naturalWidth > 0;", image);
            return Boolean.TRUE.equals(loaded);
        }
        return image.isDisplayed();
    }

    public String getOptionLabelText() {
        return getText(OPTION_LABEL);
    }

    public List<String> getAvailableSwatchOptions() {
        waitVisible(SWATCH_ITEMS);
        List<WebElement> swatches = driver.findElements(SWATCH_ITEMS);
        List<String> options = new ArrayList<>();
        for (WebElement swatch : swatches) {
            List<WebElement> imgs = swatch.findElements(By.tagName("img"));
            if (!imgs.isEmpty()) {
                String title = imgs.get(0).getDomAttribute("title");
                if (title != null && !title.isBlank()) {
                    options.add(title.trim());
                }
            }
        }
        return options;
    }

    public ProductPage selectSwatchOption(String optionTitle) {
        waitVisible(SWATCH_ITEMS);
        List<WebElement> swatches = driver.findElements(SWATCH_ITEMS);
        for (WebElement swatch : swatches) {
            List<WebElement> imgs = swatch.findElements(By.tagName("img"));
            if (!imgs.isEmpty()) {
                String title = imgs.get(0).getDomAttribute("title");
                if (title != null && title.trim().equalsIgnoreCase(optionTitle.trim())) {
                    scrollIntoView(swatch);
                    swatch.click();
                    wait.untilShort(10, wd -> {
                        String cls = swatch.getDomProperty("className");
                        return cls != null && cls.contains("ec_selected");
                    });
                    TestListener.logStep("Selected product swatch option: " + optionTitle);
                    return this;
                }
            }
        }
        throw new IllegalArgumentException("Swatch option not found: " + optionTitle);
    }

    public String getSelectedSwatchOption() {
        WebElement selectedImg = waitVisible(SELECTED_SWATCH_IMG);
        String title = selectedImg.getDomAttribute("title");
        return title != null ? title.trim() : "";
    }

    public int getSelectedQuantity() {
        String value = getDomProperty(QUANTITY_INPUT, "value");
        return Integer.parseInt(value);
    }

    public ProductPage increaseQuantityByOne() {
        click(QUANTITY_PLUS_BTN);
        return this;
    }

    public CartPage addToCart() {
        click(ADD_TO_CART_BTN);
        wait.waitForUrlContains("/my-cart");
        wait.waitForDomAndJQueryReady();
        suppressAndDismissOverlays();
        TestListener.logStep("Clicked Add to Cart and navigated to shopping cart.");
        return new CartPage(driver).waitUntilCartLoaded();
    }
}
