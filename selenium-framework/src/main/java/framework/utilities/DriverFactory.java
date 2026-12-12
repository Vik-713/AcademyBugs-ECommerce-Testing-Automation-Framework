package framework.utilities;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * Manages thread-safe WebDriver lifecycle creation and teardown.
 */
public final class DriverFactory {

    private static final Logger LOGGER = LogManager.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> DRIVER_HOLDER = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static WebDriver initDriver() {
        String browser = ConfigReader.get("browser").toLowerCase();
        boolean headless = ConfigReader.getBoolean("headless");
        int pageLoadTimeout = ConfigReader.getInt("page.load.timeout.seconds");

        WebDriver driver;
        if ("firefox".equals(browser)) {
            FirefoxOptions options = new FirefoxOptions();
            options.setPageLoadStrategy(PageLoadStrategy.NONE);
            if (headless) {
                options.addArguments("-headless");
            }
            driver = new FirefoxDriver(options);
        } else {
            ChromeOptions options = new ChromeOptions();
            // NONE prevents third-party analytics/polyfill CDNs from stalling driver.get()
            options.setPageLoadStrategy(PageLoadStrategy.NONE);
            if (headless) {
                options.addArguments("--headless=new");
            }
            options.addArguments("--window-size=1440,900");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
            driver = new ChromeDriver(options);
        }

        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeout));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        if (!headless) {
            driver.manage().window().maximize();
        }

        DRIVER_HOLDER.set(driver);
        LOGGER.info("Browser launched successfully (browser={}, headless={}).", browser, headless);
        return driver;
    }

    public static WebDriver getDriver() {
        return DRIVER_HOLDER.get();
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER_HOLDER.get();
        if (driver != null) {
            try {
                driver.quit();
                LOGGER.info("Browser closed successfully.");
            } finally {
                DRIVER_HOLDER.remove();
            }
        }
    }
}
