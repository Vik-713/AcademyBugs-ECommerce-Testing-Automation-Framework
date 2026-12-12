package framework.pages;

import framework.base.BasePage;
import framework.listeners.TestListener;
import framework.utilities.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object representing the AcademyBugs landing homepage and the Find Bugs product catalog.
 */
public class HomePage extends BasePage {

    private static final By PRIMARY_MENU = By.id("menu-primary-menu");
    private static final By NAV_FIND_BUGS_LINK = By.cssSelector("#menu-item-561 a");
    private static final By EXAMPLE_BUG_TILES = By.cssSelector("a.example-tile-div");

    private static final By PRODUCT_GRID = By.id("ec_store_product_list");
    private static final By PRODUCT_CARDS = By.cssSelector("ul#ec_store_product_list > li.ec_product_li");
    private static final By PRODUCT_TITLE_LINKS = By.cssSelector("ul#ec_store_product_list h3.ec_product_title_type1 > a");
    private static final By RESULTS_SHOWING_LABEL = By.cssSelector("span.ec_product_page_showing");
    private static final By SORT_SELECT = By.id("sortfield");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage openHomepage() {
        String url = ConfigReader.get("base.url");
        navigateTo(url);
        waitVisible(PRIMARY_MENU);
        waitVisible(EXAMPLE_BUG_TILES);
        suppressAndDismissOverlays();
        TestListener.logStep("Navigated to AcademyBugs homepage: " + url);
        return this;
    }

    public boolean isHomepageLoaded() {
        String title = getPageTitle();
        boolean hasMenu = isDisplayed(PRIMARY_MENU);
        boolean hasTiles = isDisplayed(EXAMPLE_BUG_TILES);
        return title.contains("AcademyBugs") && hasMenu && hasTiles;
    }

    public HomePage navigateToFindBugsCatalog() {
        click(NAV_FIND_BUGS_LINK);
        wait.waitForUrlContains("/find-bugs");
        wait.waitForDomAndJQueryReady();
        suppressAndDismissOverlays();
        waitVisible(PRODUCT_GRID);
        TestListener.logStep("Navigated to Find Bugs product catalog (/find-bugs/).");
        return this;
    }

    public HomePage openCatalogDirectly() {
        navigateTo(ConfigReader.get("base.url") + "find-bugs/");
        waitVisible(PRODUCT_GRID);
        TestListener.logStep("Opened Find Bugs product catalog directly.");
        return this;
    }

    public int getCatalogProductCount() {
        waitVisible(PRODUCT_CARDS);
        List<WebElement> cards = driver.findElements(PRODUCT_CARDS);
        int visibleCount = 0;
        for (WebElement card : cards) {
            if (card.isDisplayed()) {
                visibleCount++;
            }
        }
        return visibleCount;
    }

    public String getResultsSummaryText() {
        return getText(RESULTS_SHOWING_LABEL);
    }

    public HomePage sortProductsBy(String visibleText) {
        selectByVisibleText(SORT_SELECT, visibleText);
        wait.waitForDomAndJQueryReady();
        waitVisible(PRODUCT_GRID);
        TestListener.logStep("Sorted product catalog using option: " + visibleText);
        return this;
    }

    public ProductPage selectProductByName(String productName) {
        waitVisible(PRODUCT_TITLE_LINKS);
        List<WebElement> links = driver.findElements(PRODUCT_TITLE_LINKS);
        for (WebElement link : links) {
            if (link.isDisplayed() && link.getText().trim().equalsIgnoreCase(productName.trim())) {
                scrollIntoView(link);
                link.click();
                wait.waitForUrlContains("/store/");
                wait.waitForDomAndJQueryReady();
                suppressAndDismissOverlays();
                TestListener.logStep("Selected product from catalog: " + productName);
                return new ProductPage(driver);
            }
        }
        throw new IllegalArgumentException("Product not found in catalog: " + productName);
    }

    public CartPage openCartDirectly() {
        CartPage cartPage = new CartPage(driver);
        return cartPage.open();
    }
}
