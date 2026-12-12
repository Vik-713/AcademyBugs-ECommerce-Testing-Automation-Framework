package framework.utilities;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Explicit wait helpers supporting dynamic Ajax rendering and responsive duplicate DOM nodes.
 */
public class WaitUtil {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public WaitUtil(WebDriver driver, int timeoutSeconds) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
    }

    /**
     * Waits for DOM interactivity/completion and for jQuery ready state when jQuery is present.
     */
    public void waitForDomAndJQueryReady() {
        wait.until((ExpectedCondition<Boolean>) wd -> {
            if (!(wd instanceof JavascriptExecutor js)) {
                return true;
            }
            Object ready = js.executeScript(
                    "return (document.readyState === 'interactive' || document.readyState === 'complete')"
                            + " && (typeof window.jQuery !== 'function' || window.jQuery.isReady === true);");
            return Boolean.TRUE.equals(ready);
        });
    }

    /**
     * Returns the first displayed element matching the locator.
     * Avoids failing on hidden responsive/mobile elements placed earlier in DOM order.
     */
    public WebElement waitForFirstVisible(By locator) {
        return wait.until(wd -> {
            List<WebElement> candidates = wd.findElements(locator);
            for (WebElement candidate : candidates) {
                try {
                    if (candidate.isDisplayed()) {
                        return candidate;
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry on next poll cycle if DOM re-rendered
                }
            }
            return null;
        });
    }

    /**
     * Returns the first displayed and enabled element matching the locator.
     */
    public WebElement waitForFirstClickable(By locator) {
        return wait.until(wd -> {
            List<WebElement> candidates = wd.findElements(locator);
            for (WebElement candidate : candidates) {
                try {
                    if (candidate.isDisplayed() && candidate.isEnabled()) {
                        return candidate;
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry on next poll cycle
                }
            }
            return null;
        });
    }

    /**
     * Returns the first visible element containing non-blank text.
     */
    public String waitForNonBlankText(By locator) {
        return wait.until(wd -> {
            List<WebElement> candidates = wd.findElements(locator);
            for (WebElement candidate : candidates) {
                try {
                    if (candidate.isDisplayed()) {
                        String text = candidate.getText();
                        if (text != null && !text.trim().isEmpty()) {
                            return text.trim();
                        }
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Retry
                }
            }
            return null;
        });
    }

    public void waitForInvisibility(By locator, int shortTimeoutSeconds) {
        new WebDriverWait(driver, Duration.ofSeconds(shortTimeoutSeconds)).until(wd -> {
            List<WebElement> elements = wd.findElements(locator);
            for (WebElement element : elements) {
                try {
                    if (element.isDisplayed()) {
                        return false;
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Detached element is no longer visible
                }
            }
            return true;
        });
    }

    public void waitForUrlContains(String urlFragment) {
        wait.until(wd -> {
            String currentUrl = wd.getCurrentUrl();
            return currentUrl != null && currentUrl.contains(urlFragment);
        });
    }

    public <T> T until(ExpectedCondition<T> condition) {
        return wait.until(condition);
    }

    public <T> T untilShort(int seconds, ExpectedCondition<T> condition) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(condition);
    }
}
