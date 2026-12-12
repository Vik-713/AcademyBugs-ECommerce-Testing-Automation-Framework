# Test Case Documentation — AcademyBugs STQA Case Study 47

This document specifies all **seven functional UI automation test cases** (six Selenium TestNG cases and one Cypress E2E case) alongside the **three Apache JMeter performance test scenarios**. Every test case ID, step, assertion, and recorded result matches the executed code and observed tool outputs from `2026-12-11`.

---

## Part 1 — Selenium Automated Test Cases (TestNG + POM)

### TC01 — Homepage and Product Navigation
- **Test Case ID:** `TC01` (`NavigationTests.TC01_HomepageAndProductNavigation`)
- **Test Case Title:** Homepage and Product Navigation
- **Objective:** Verify that the AcademyBugs homepage loads cleanly and users can navigate via the primary navigation bar to the product catalog and product detail page.
- **Preconditions:** Internet connectivity; `https://academybugs.com/` accessible; headless Chrome `159` launched via `BaseTest`.
- **Test Data:** Base URL `https://academybugs.com/`, Catalog link `#menu-item-561 a`, Product `DNK Yellow Shoes`
- **Test Steps:**
  1. Launch Chrome and open `https://academybugs.com/` (`HomePage.openHomepage()`).
  2. Suppress cookie banner (`#cc-window`) and first-visit Tutorial modal (`.TourTip`).
  3. Assert homepage title contains `AcademyBugs`, primary menu (`#menu-primary-menu`) is visible, and example bug tiles (`a.example-tile-div`) render.
  4. Click **Find Bugs** (`#menu-item-561 a`) to navigate to `/find-bugs/`.
  5. Verify catalog grid renders `18` product items and `span.ec_product_page_showing` displays `"Showing all 18 results"`.
  6. Click `DNK Yellow Shoes` title link (`h3.ec_product_title_type1 > a`) and verify product detail page loads cleanly.
- **Expected Result:** Homepage, 18-item catalog, and `DNK Yellow Shoes` detail page load cleanly with matching product title.
- **Actual Result:** Navigated to `/`, clicked **Find Bugs**, verified `18` catalog items (`Showing all 18 results`), opened `/store/dnk-yellow-shoes/`, and confirmed title `DNK Yellow Shoes`.
- **Execution Status:** **Pass**

---

### TC02 — Product Details Validation
- **Test Case ID:** `TC02` (`ProductTests.TC02_ProductDetailsValidation`)
- **Test Case Title:** Product Details Validation
- **Objective:** Verify that a selected product displays its title, rendered main image, price, SKU/model number, stock availability, and description text.
- **Preconditions:** `https://academybugs.com/find-bugs/` accessible.
- **Test Data:** Product `DNK Yellow Shoes`, Expected Price `$45.00`, Expected Model `4481370`
- **Test Steps:**
  1. Open `/find-bugs/` catalog (`HomePage.openCatalogDirectly()`).
  2. Select `DNK Yellow Shoes` to open `/store/dnk-yellow-shoes/`.
  3. Verify `.ec_details_right h1.ec_details_title` equals `DNK Yellow Shoes`.
  4. Verify `.ec_details_main_image img` is visible and `complete && naturalWidth > 0`.
  5. Verify `.ec_details_right .ec_details_price span.ec_product_price` displays `$45.00`.
  6. Verify `.ec_details_model_number` contains `4481370`, `.ec_details_stock_total` contains `Left in Stock` (`35 Left in Stock`), and `.ec_details_description_content` is non-blank.
- **Expected Result:** All core product fields render visibly and match catalog data.
- **Actual Result:** Verified `DNK Yellow Shoes` title, loaded image (`naturalWidth > 0`), price `$45.00`, model `4481370`, stock `35 Left in Stock`, and non-blank description text (note: Lorem Ipsum copy separately logged as exploratory defect `BUG-004`).
- **Execution Status:** **Pass**

---

### TC03 — Add Product to Shopping Cart
- **Test Case ID:** `TC03` (`CartTests.TC03_AddProductToCart`)
- **Test Case Title:** Add Product to Shopping Cart
- **Objective:** Verify that clicking Add to Cart adds the chosen product to the shopping cart with accurate line item pricing.
- **Preconditions:** Fresh browser session (empty cart).
- **Test Data:** Product `DNK Yellow Shoes`, Unit Price `$45.00`
- **Test Steps:**
  1. Open `/find-bugs/` and select `DNK Yellow Shoes`.
  2. Click **ADD TO CART** (`input[type='submit']`) in `.ec_details_right`.
  3. Wait for navigation to `https://academybugs.com/my-cart/` and `#wpeasycart_cart_holder` row hydration.
  4. Verify `DNK Yellow Shoes` appears inside `tr.ec_cartitem_row a.ec_cartitem_title`.
  5. Verify initial quantity (`input.ec_quantity`) equals `1`, unit price equals `45.00`, cart subtotal (`#ec_cart_subtotal`) equals `45.00`, and `CHECKOUT` button (`a.ec_cart_button_checkout`) is displayed.
- **Expected Result:** Product appears in shopping cart with quantity `1` and `$45.00` unit price/subtotal.
- **Actual Result:** Product added cleanly; `/my-cart/` rendered `DNK Yellow Shoes`, quantity `1`, unit price `$45.00`, subtotal `$45.00`, and `CHECKOUT` button.
- **Execution Status:** **Pass**

---

### TC04 — Cart Quantity Update and Grand Total Validation
- **Test Case ID:** `TC04` (`CartTests.TC04_CartQuantityAndTotalValidation`)
- **Test Case Title:** Cart Quantity Update and Grand Total Calculation
- **Objective:** Verify updating cart quantity past 2 updates the displayed quantity and calculates `Grand Total = Cart Subtotal + Shipping`.
- **Preconditions:** Fresh browser session; `DNK Yellow Shoes` added to `/my-cart/` (`max="10"`, stock `35`).
- **Test Data:** Target Quantity `3`, Expected Unit Price `$45.00`, Shipping `$7.99`
- **Test Steps:**
  1. Add `DNK Yellow Shoes` to `/my-cart/`.
  2. Increment quantity via `input.ec_plus` to `3` and click **UPDATE** (`div.ec_cartitem_update_button`).
  3. Wait for jQuery Ajax update completion (`jQuery.active === 0`).
  4. Assert displayed quantity (`input.ec_quantity`) equals `3`.
  5. Assert `#ec_cart_total` equals `#ec_cart_subtotal + #ec_cart_shipping`.
- **Expected Result:** Quantity becomes `3` (`Subtotal = $135.00`) and Grand Total equals `Subtotal + Shipping`.
- **Actual Result:** Quantity reverted to **`2`** (`Subtotal = $90.00`, `Shipping = $7.99`), and `#ec_cart_total` rendered **`$197.99`** instead of expected `$97.99` (+$100.00 inflation). Test failed honestly exposing `BUG-001` & `BUG-002`; failure screenshot captured at `selenium-framework/screenshots/TC04_CartQuantityAndTotalValidation_FAILURE_20261212_000909.png`.
- **Execution Status:** **Fail** *(Expected application defect failure)*

---

### TC05 — Remove Product from Shopping Cart
- **Test Case ID:** `TC05` (`CartTests.TC05_RemoveProductFromCart`)
- **Test Case Title:** Remove Product from Cart
- **Objective:** Verify removing a product from the shopping cart deletes the line item and displays the empty cart state.
- **Preconditions:** `DNK Yellow Shoes` present in `/my-cart/`.
- **Test Data:** Product `DNK Yellow Shoes`
- **Test Steps:**
  1. Add `DNK Yellow Shoes` to `/my-cart/`.
  2. Assert `DNK Yellow Shoes` row is visible.
  3. Click the row delete icon (`tr.ec_cartitem_row td:first-child > div.ec_cartitem_delete`).
  4. Wait until product row disappears from DOM and `.ec_cart_empty` banner appears.
  5. Assert product is no longer present and `isCartEmpty()` is true.
- **Expected Result:** Product row is removed and empty cart message is shown.
- **Actual Result:** Clicking `div.ec_cartitem_delete` removed `DNK Yellow Shoes` and rendered `.ec_cart_empty`.
- **Execution Status:** **Pass**

---

### TC06 — Product Selection and Variation Swatch UI Validation
- **Test Case ID:** `TC06` (`ProductTests.TC06_ProductSelectionAndVariationUI`)
- **Test Case Title:** Product Selection and Variation Swatch UI Validation
- **Objective:** Verify selecting a product size swatch updates its active UI selection state and carries the product into the shopping cart with incremented quantity.
- **Preconditions:** Product with swatch variations (`Fall Coat`) present in `/find-bugs/` catalog.
- **Test Data:** Product `Fall Coat`, Size Swatch `Medium`, Quantity `2`
- **Test Steps:**
  1. Open `/find-bugs/` and select `Fall Coat` (`/store/fall-coat/`).
  2. Collect available swatch options (`ul.ec_details_swatches > li.ec_details_swatch img[title]`) and verify `Medium` exists among `[X-Small, Small, Medium, Large, X-Large]`.
  3. Click the `Medium` swatch and assert active class `ec_selected` is applied on that swatch item.
  4. Click `+` (`input.ec_plus`) once and verify product detail quantity becomes `2`.
  5. Click **ADD TO CART** and verify `Fall Coat` appears in `/my-cart/` with quantity `2`.
- **Expected Result:** Size swatch `Medium` shows `ec_selected` active class and cart contains `Fall Coat` with quantity `2`.
- **Actual Result:** Verified all 5 size swatches, selected `Medium` (`ec_selected` applied), incremented quantity to `2`, and confirmed `Fall Coat` added to cart with quantity `2`.
- **Execution Status:** **Pass**

---

## Part 2 — Cypress Automated Test Case

### CYPRESS-TC01 — E-Commerce Add-to-Cart Workflow
- **Test Case ID:** `CYPRESS-TC01` (`cypress-framework/cypress/e2e/cart.cy.js`)
- **Test Case Title:** E-Commerce Add-to-Cart Workflow
- **Objective:** Independently verify the complete homepage-to-cart checkout-ready journey using Cypress and fixture test data.
- **Preconditions:** Node.js, Cypress `16.5.1`, Chrome `159`, `tutorial-first-display` suppressed via `onBeforeLoad`, dead `cdn.polyfill.io` blocked in `cypress.config.js`.
- **Test Data:** Fixture `cypress/fixtures/products.json` (`DNK Yellow Shoes`, slug `dnk-yellow-shoes`, price `$45.00`)
- **Test Steps:**
  1. `cy.visit('/')` and assert page title includes `AcademyBugs` and `#menu-primary-menu` is visible.
  2. Call `cy.dismissOverlays()` to clear consent banners if displayed.
  3. Click `#menu-item-561 a`, confirm URL includes `/find-bugs` and `18` `li.ec_product_li` cards render.
  4. Click `DNK Yellow Shoes` title link (`ul#ec_store_product_list h3.ec_product_title_type1 > a`).
  5. Confirm URL includes `/store/dnk-yellow-shoes`, desktop title shows `DNK Yellow Shoes`, price shows `$45.00`, and main image `naturalWidth > 0`.
  6. Click `.ec_details_right .ec_details_add_to_cart input[type="submit"]` (`ADD TO CART`).
  7. Confirm redirect to `/my-cart`, 1 row in `tr.ec_cartitem_row`, title `DNK Yellow Shoes`, price `$45.00`, quantity `1`, subtotal `$45.00`, and visible `CHECKOUT` link targeting `ec_page=checkout_info`.
- **Expected Result:** Complete flow executes cleanly and validates product and cart attributes.
- **Actual Result:** Passed `1` of `1` specs cleanly in `19.76s` (`Chrome 159 headless`, `0` screenshots triggered on failure).
- **Execution Status:** **Pass**

---

## Part 3 — Apache JMeter Performance Scenarios

| Scenario ID | JMX Plan File | Thread Configuration | Verified Target Endpoints | Validation & Assertions | Execution Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **JM-01** | `jmeter/scenarios/baseline-test.jmx` | `2` users, `4s` ramp-up, `2` loops (`1000ms` think time) | `/`, `/find-bugs/`, `/store/dnk-yellow-shoes/`, `/my-cart/` (`https://academybugs.com`) | HTTP `200` assertion; catalog text `"DNK Yellow Shoes"` check; Summary Report | **Not Run** *(Apache JMeter CLI not installed in environment; `.jmx` XML & hashTree parity validated)* |
| **JM-02** | `jmeter/scenarios/load-test.jmx` | `5` users, `15s` ramp-up, `3` loops (`1500ms` think time) | `/`, `/find-bugs/`, `/store/dnk-yellow-shoes/`, `/store/fall-coat/`, `/my-cart/` (`http://127.0.0.1:8089` mock) | HTTP `200`, content assertions, Duration SLA `<= 5000ms`, Summary Report | **Not Run** *(Apache JMeter CLI not installed locally; `.jmx` XML validated; Node mock server verified HTTP 200 across all 5 routes)* |
| **JM-03** | `jmeter/scenarios/stress-test.jmx` | `25` users, `30s` ramp-up, `5` loops (`300ms` think time) | `/`, `/find-bugs/`, `/store/dnk-yellow-shoes/`, `/my-cart/` (`http://127.0.0.1:8089` mock only) | HTTP `200`, catalog assertion, `stoptest` safety cap on Duration `> 3000ms`, Summary Report | **Not Run** *(Stress load prohibited against public website; JMX & local mock server validated)* |
