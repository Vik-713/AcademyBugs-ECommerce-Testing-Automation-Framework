package tests;

import framework.base.BaseTest;
import framework.listeners.TestListener;
import framework.pages.CartPage;
import framework.pages.HomePage;
import framework.pages.ProductPage;
import framework.utilities.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;

/**
 * Shopping cart E2E tests covering Add to Cart, Quantity Update/Total calculation, and Item Removal (TC03-TC05).
 */
public class CartTests extends BaseTest {

    @Test(
            groups = {"smoke", "cart"},
            description = "TC03 - Verify adding a product adds it to the shopping cart with accurate line item pricing."
    )
    public void TC03_AddProductToCart() {
        String productName = ConfigReader.get("default.product.name");
        String expectedPrice = ConfigReader.get("default.product.price");

        ProductPage productPage = new HomePage(driver)
                .openCatalogDirectly()
                .selectProductByName(productName);

        CartPage cartPage = productPage.addToCart();

        Assert.assertTrue(cartPage.isProductPresentInCart(productName), "Added product missing from shopping cart.");
        Assert.assertEquals(cartPage.getProductQuantity(productName), 1, "Initial cart quantity should be 1.");
        Assert.assertEquals(cartPage.getProductUnitPrice(productName), new BigDecimal("45.00"), "Unit price mismatch.");
        Assert.assertEquals(cartPage.getSubtotal(), new BigDecimal("45.00"), "Cart subtotal mismatch for " + expectedPrice);
        Assert.assertTrue(cartPage.isCheckoutButtonDisplayed(), "Checkout CTA button should be displayed in cart.");

        TestListener.logStep("Verified '" + productName + "' added to shopping cart cleanly.");
    }

    @Test(
            groups = {"functional", "cart", "defect-check"},
            description = "TC04 - Verify updating cart quantity past 2 updates quantity and calculates exact Grand Total (exposes seeded defects)."
    )
    public void TC04_CartQuantityAndTotalValidation() {
        String productName = ConfigReader.get("default.product.name");

        CartPage cartPage = new HomePage(driver)
                .openCatalogDirectly()
                .selectProductByName(productName)
                .addToCart();

        Assert.assertTrue(cartPage.isProductPresentInCart(productName), "Precondition failed: product not added to cart.");

        int desiredQuantity = 3;
        cartPage.updateProductQuantity(productName, desiredQuantity);

        int actualQuantity = cartPage.getProductQuantity(productName);
        BigDecimal subtotal = cartPage.getSubtotal();
        BigDecimal shipping = cartPage.getShippingCost();
        BigDecimal actualGrandTotal = cartPage.getGrandTotal();
        BigDecimal expectedGrandTotal = subtotal.add(shipping);

        TestListener.logStep("Post-update cart state: qty=" + actualQuantity
                + ", subtotal=$" + subtotal
                + ", shipping=$" + shipping
                + ", grandTotal=$" + actualGrandTotal
                + " (expected $" + expectedGrandTotal + ")");

        // Explicit assertions expose AcademyBugs's seeded quantity-cap (<=2) and +$100 grand total defects honestly
        Assert.assertEquals(actualQuantity, desiredQuantity,
                "Cart failed to update product quantity to " + desiredQuantity
                        + " (actual quantity stayed at " + actualQuantity + ", popup displayed=" + cartPage.isBugPopupDisplayed() + ").");
        Assert.assertEquals(actualGrandTotal, expectedGrandTotal,
                "Cart Grand Total mismatch: expected Subtotal ($" + subtotal + ") + Shipping ($" + shipping
                        + ") = $" + expectedGrandTotal + ", but actual Grand Total was $" + actualGrandTotal + ".");
    }

    @Test(
            groups = {"functional", "cart"},
            description = "TC05 - Verify clicking the cart remove action deletes the product and shows empty cart state."
    )
    public void TC05_RemoveProductFromCart() {
        String productName = ConfigReader.get("default.product.name");

        CartPage cartPage = new HomePage(driver)
                .openCatalogDirectly()
                .selectProductByName(productName)
                .addToCart();

        Assert.assertTrue(cartPage.isProductPresentInCart(productName), "Product should appear before removal.");

        cartPage.removeProduct(productName);

        Assert.assertFalse(cartPage.isProductPresentInCart(productName), "Removed product should no longer appear in cart.");
        Assert.assertTrue(cartPage.isCartEmpty(), "Cart should display empty state after removing the only product.");

        TestListener.logStep("Verified '" + productName + "' was removed cleanly and cart entered empty state.");
    }
}
