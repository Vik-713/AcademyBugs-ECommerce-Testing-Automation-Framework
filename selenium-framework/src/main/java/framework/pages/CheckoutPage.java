package framework.pages;

import framework.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.math.BigDecimal;

/**
 * Page Object representing the AcademyBugs Checkout Details step (?ec_page=checkout_info).
 */
public class CheckoutPage extends BasePage {

    private static final By BILLING_COUNTRY = By.id("ec_cart_billing_country");
    private static final By BILLING_FIRST_NAME = By.id("ec_cart_billing_first_name");
    private static final By BILLING_LAST_NAME = By.id("ec_cart_billing_last_name");
    private static final By BILLING_ADDRESS = By.id("ec_cart_billing_address");
    private static final By BILLING_CITY = By.id("ec_cart_billing_city");
    private static final By BILLING_STATE = By.id("ec_cart_billing_state");
    private static final By BILLING_ZIP = By.id("ec_cart_billing_zip");
    private static final By BILLING_PHONE = By.id("ec_cart_billing_phone");
    private static final By CONTACT_EMAIL = By.id("ec_contact_email");
    private static final By CONTACT_EMAIL_RETYPE = By.id("ec_contact_email_retype");
    private static final By CONTINUE_TO_SHIPPING_BTN = By.cssSelector("input.ec_cart_button.ec_checkout_details_submit");
    private static final By CHECKOUT_GRAND_TOTAL = By.id("ec_cart_total");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public boolean isCheckoutDetailsLoaded() {
        return getCurrentUrl().contains("ec_page=checkout_info")
                && isDisplayed(BILLING_COUNTRY)
                && isDisplayed(BILLING_FIRST_NAME)
                && isDisplayed(CONTINUE_TO_SHIPPING_BTN);
    }

    public void enterBillingAndContactDetails(
            String country,
            String firstName,
            String lastName,
            String address,
            String city,
            String state,
            String zip,
            String phone,
            String email) {
        selectByVisibleText(BILLING_COUNTRY, country);
        typeText(BILLING_FIRST_NAME, firstName);
        typeText(BILLING_LAST_NAME, lastName);
        typeText(BILLING_ADDRESS, address);
        typeText(BILLING_CITY, city);
        typeText(BILLING_STATE, state);
        typeText(BILLING_ZIP, zip);
        typeText(BILLING_PHONE, phone);
        typeText(CONTACT_EMAIL, email);
        typeText(CONTACT_EMAIL_RETYPE, email);
    }

    public BigDecimal getCheckoutGrandTotal() {
        return parseCurrency(getText(CHECKOUT_GRAND_TOTAL));
    }
}
