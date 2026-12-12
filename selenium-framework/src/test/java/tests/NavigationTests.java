package tests;

import framework.base.BaseTest;
import framework.listeners.TestListener;
import framework.pages.HomePage;
import framework.pages.ProductPage;
import framework.utilities.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Navigation tests covering homepage loading and catalog-to-product routing (TC01).
 */
public class NavigationTests extends BaseTest {

    @Test(
            groups = {"smoke", "navigation"},
            description = "TC01 - Verify AcademyBugs homepage loads and user can navigate to catalog and product details."
    )
    public void TC01_HomepageAndProductNavigation() {
        String expectedProduct = ConfigReader.get("default.product.name");

        HomePage homePage = new HomePage(driver).openHomepage();
        Assert.assertTrue(homePage.isHomepageLoaded(), "Homepage should load primary menu and bug example tiles.");

        homePage.navigateToFindBugsCatalog();
        int productCount = homePage.getCatalogProductCount();
        String resultsSummary = homePage.getResultsSummaryText();
        TestListener.logStep("Catalog displayed " + productCount + " products (" + resultsSummary + ").");
        Assert.assertEquals(productCount, 18, "Product catalog should display all 18 listed products.");
        Assert.assertTrue(resultsSummary.contains("18"), "Results counter should indicate 18 results.");

        ProductPage productPage = homePage.selectProductByName(expectedProduct);
        Assert.assertTrue(productPage.isProductDetailsDisplayed(), "Product detail view should render for " + expectedProduct);
        Assert.assertEquals(productPage.getProductTitle(), expectedProduct, "Navigated product title mismatch.");
    }
}
