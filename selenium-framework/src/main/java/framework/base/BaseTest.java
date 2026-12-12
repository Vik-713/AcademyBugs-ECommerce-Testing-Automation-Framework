package framework.base;

import framework.utilities.ConfigReader;
import framework.utilities.DriverFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Base TestNG test class managing per-test WebDriver initialization and guaranteed teardown.
 */
public abstract class BaseTest {

    protected final Logger logger = LogManager.getLogger(getClass());
    protected WebDriver driver;
    protected String baseUrl;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        baseUrl = ConfigReader.get("base.url");
        driver = DriverFactory.initDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }
}
