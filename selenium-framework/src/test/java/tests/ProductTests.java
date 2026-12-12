package tests;

import framework.base.BaseTest;
import framework.listeners.TestListener;
import framework.pages.CartPage;
import framework.pages.HomePage;
import framework.pages.ProductPage;
import framework.utilities.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Product catalog detail and interactive UI option tests (TC02, TC06).
 */
public class ProductTests extends BaseTest {

    @Test(
            groups = {"functional", "product"},
            description = "TC02 - Verify selected product displays accurate title, loaded image, price, SKU, and stock details."
    )
    public void TC02_ProductDetailsValidation() {
        String productName = ConfigReader.get("default.product.name");
        String expectedPrice = ConfigReader.get("default.product.price");

        ProductPage productPage = new HomePage(driver)
                .openCatalogDirectly()
                .selectProductByName(productName);

        Assert.assertTrue(productPage.isProductDetailsDisplayed(), "Product detail page did not load.");
        Assert.assertEquals(productPage.getProductTitle(), productName, "Product title mismatch.");
        Assert.assertTrue(productPage.isMainImageLoaded(), "Main product image failed to load (naturalWidth == 0).");
        Assert.assertEquals(productPage.getDisplayedPriceText(), expectedPrice, "Product unit price mismatch.");
        Assert.assertTrue(productPage.getModelNumberText().contains("4481370"), "Model number mismatch.");
        Assert.assertTrue(productPage.getStockText().contains("Left in Stock"), "Stock availability label missing.");
        Assert.assertFalse(productPage.getDescriptionText().isBlank(), "Product description should not be blank.");

        TestListener.logStep("Validated product details cleanly for: " + productName
                + " | Price=" + productPage.getDisplayedPriceText()
                + " | Stock=" + productPage.getStockText());
    }

    @Test(
            groups = {"functional", "ui"},
            description = "TC06 - Verify product variation swatch selection updates active UI state and carries to cart."
    )
    public void TC06_ProductSelectionAndVariationUI() {
        String variantProduct = ConfigReader.get("variant.product.name");
        String targetSize = ConfigReader.get("variant.option.size");

        ProductPage productPage = new HomePage(driver)
                .openCatalogDirectly()
                .selectProductByName(variantProduct);

        List<String> availableOptions = productPage.getAvailableSwatchOptions();
        TestListener.logStep("Available swatch options on " + variantProduct + ": " + availableOptions);
        Assert.assertTrue(availableOptions.contains(targetSize), "Target size swatch missing: " + targetSize);

        productPage.selectSwatchOption(targetSize);
        Assert.assertEquals(productPage.getSelectedSwatchOption(), targetSize,
                "Selected swatch should display active ec_selected state for " + targetSize);

        productPage.increaseQuantityByOne();
        Assert.assertEquals(productPage.getSelectedQuantity(), 2, "Product detail quantity stepper should reflect 2.");

        CartPage cartPage = productPage.addToCart();
        Assert.assertTrue(cartPage.isProductPresentInCart(variantProduct),
                "Selected variant product should be present in shopping cart after adding.");
        Assert.assertEquals(cartPage.getProductQuantity(variantProduct), 2,
                "Cart quantity should match selected product quantity of 2.");
    }
}
