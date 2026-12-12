package framework.base;

import framework.utilities.ConfigReader;
import framework.utilities.WaitUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.math.BigDecimal;
import java.util.List;

/**
 * Shared parent class for all Page Objects encapsulating common Selenium interactions,
 * explicit waits, and modal/overlay dismissal for AcademyBugs.
 */
public abstract class BasePage {

    protected final Logger logger = LogManager.getLogger(getClass());
    protected final WebDriver driver;
    protected final WaitUtil wait;

    private static final By COOKIE_ACCEPT_BTN = By.cssSelector("#cc-window a.cc-btn.cc-save.cc-allow");
    private static final By COOKIE_DISMISS_BTN = By.cssSelector("#cc-window a.cc-btn.cc-dismiss");
    private static final By TOUR_TIP_CLOSE_BTN = By.cssSelector(".TourTip .pum-close, #TourTip0 .popmake-close");
    private static final By TOUR_TIP_CONTAINER = By.cssSelector("#TourTip0, .TourTip");
    private static final By BUG_POPUP_MODAL = By.cssSelector("div#bug-popup");
    private static final By BUG_POPUP_CLOSE = By.cssSelector("span#close-popup");

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtil(driver, ConfigReader.getInt("explicit.wait.seconds"));
    }

    public void navigateTo(String url) {
        driver.get(url);
        wait.waitForDomAndJQueryReady();
        suppressAndDismissOverlays();
        logger.info("Navigated to URL: {}", url);
    }

    public String getPageTitle() {
        wait.waitForDomAndJQueryReady();
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Dismisses Complianz cookie banner and AcademyBugs guided TourTip tutorial if visible.
     */
    public void suppressAndDismissOverlays() {
        if (driver instanceof JavascriptExecutor js) {
            try {
                js.executeScript("localStorage.setItem('tutorial-first-display', 'false');");
            } catch (Exception ignored) {
                // Storage might be unavailable on non-HTTP pages
            }
        }

        clickIfVisible(TOUR_TIP_CLOSE_BTN);
        try {
            wait.waitForInvisibility(TOUR_TIP_CONTAINER, 2);
        } catch (TimeoutException ignored) {
            // Proceed cleanly if tour fade transition continues
        }

        if (!clickIfVisible(COOKIE_ACCEPT_BTN)) {
            clickIfVisible(COOKIE_DISMISS_BTN);
        }
    }

    public boolean isBugPopupDisplayed() {
        List<WebElement> popups = driver.findElements(BUG_POPUP_MODAL);
        for (WebElement popup : popups) {
            if (popup.isDisplayed()) {
                return true;
            }
        }
        return false;
    }

    public String getBugPopupText() {
        if (!isBugPopupDisplayed()) {
            return "";
        }
        return driver.findElement(BUG_POPUP_MODAL).getText().trim();
    }

    public void closeBugPopupIfVisible() {
        clickIfVisible(BUG_POPUP_CLOSE);
    }

    protected WebElement waitVisible(By locator) {
        return wait.waitForFirstVisible(locator);
    }

    protected void click(By locator) {
        WebElement element = wait.waitForFirstClickable(locator);
        scrollIntoView(element);
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            suppressAndDismissOverlays();
            jsClick(element);
        }
    }

    protected void jsClick(WebElement element) {
        if (driver instanceof JavascriptExecutor js) {
            js.executeScript("arguments[0].click();", element);
        }
    }

    protected boolean clickIfVisible(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        for (WebElement el : elements) {
            try {
                if (el.isDisplayed() && el.isEnabled()) {
                    el.click();
                    return true;
                }
            } catch (Exception ignored) {
                // Element already dismissed or animating out
            }
        }
        return false;
    }

    protected void typeText(By locator, String text) {
        WebElement element = wait.waitForFirstVisible(locator);
        scrollIntoView(element);
        element.clear();
        element.sendKeys(text);
    }

    protected void selectByVisibleText(By locator, String optionText) {
        WebElement selectEl = wait.waitForFirstVisible(locator);
        scrollIntoView(selectEl);
        new Select(selectEl).selectByVisibleText(optionText);
    }

    protected String getText(By locator) {
        return wait.waitForNonBlankText(locator);
    }

    protected String getDomProperty(By locator, String propertyName) {
        WebElement element = wait.waitForFirstVisible(locator);
        String value = element.getDomProperty(propertyName);
        return value != null ? value.trim() : "";
    }

    protected String getDomAttribute(By locator, String attributeName) {
        WebElement element = wait.waitForFirstVisible(locator);
        String value = element.getDomAttribute(attributeName);
        return value != null ? value.trim() : "";
    }

    protected boolean isDisplayed(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        for (WebElement el : elements) {
            try {
                if (el.isDisplayed()) {
                    return true;
                }
            } catch (Exception ignored) {
                // Retry or treat as not displayed
            }
        }
        return false;
    }

    protected void scrollIntoView(WebElement element) {
        if (driver instanceof JavascriptExecutor js) {
            js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
        }
    }

    /**
     * Parses USD formatted price text (e.g. "$45.00", "$1,152.99") into BigDecimal.
     */
    public static BigDecimal parseCurrency(String currencyText) {
        if (currencyText == null || currencyText.isBlank()) {
            throw new IllegalArgumentException("Cannot parse blank currency string.");
        }
        String sanitized = currencyText.replaceAll("[^0-9.-]", "");
        return new BigDecimal(sanitized);
    }
}
