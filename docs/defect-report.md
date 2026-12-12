# AcademyBugs Detailed Defect Report

**Application Under Test:** [AcademyBugs.com](https://academybugs.com/)  
**Date Reported:** 2026-12-11  
**Test Environment:** macOS (`aarch64`), Google Chrome `159.0.8154.58`, Java `17.0.13`, Selenium `4.27.0`, Cypress `16.5.1`  

> **Policy:** All defects listed below were directly observed during live interactive inspection (`Chrome DevTools` / page DOM / JavaScript handlers) and/or automated test runs on `2026-12-11`. Zero hypothetical or unverified defects are included.

---

## Summary & Severity Distribution

| Defect ID | Title | Module | Severity | Priority | Status | Related Test Case |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **BUG-001** | Cart and checkout Grand Total inflated by +\$100.00 | Shopping Cart / Checkout | Critical | P1 | Open | `TC04` (also observed in `TC03`, `CYPRESS-TC01`) |
| **BUG-002** | Product quantity in shopping cart cannot be updated past 2 | Shopping Cart | High | P1 | Open | `TC04` |
| **BUG-003** | Manufacturer link on product detail page returns 404 error | Product Details | Medium | P2 | Open | `TC02` (Exploratory) |
| **BUG-004** | Non-English placeholder copy (Lorem Ipsum) and mismatched coat option label | Product Details | Medium | P3 | Open | `TC02`, `TC06` (Exploratory) |
| **BUG-005** | Dark Grey Jeans catalog thumbnail offset/clipped by injected `padding-right: 30px` | Product Catalog | Low | P3 | Open | `TC01` (Exploratory) |
| **BUG-006** | Sidebar "HOT ITEM" thumbnail links to broken `/anchor-bracelet` path instead of product URL | Store Sidebar | Medium | P2 | Open | `TC03` (Exploratory) |
| **BUG-007** | Catalog results-per-page links and currency switcher freeze/crash UI | Catalog / Sidebar | High | P2 | Open | `TC01` (Exploratory) |

### Distribution Breakdown
- **Critical:** 1 (`BUG-001`)
- **High:** 2 (`BUG-002`, `BUG-007`)
- **Medium:** 3 (`BUG-003`, `BUG-004`, `BUG-006`)
- **Low:** 1 (`BUG-005`)

---

## Detailed Defect Entries

### BUG-001 — Shopping Cart and Checkout Grand Total Inflated by +\$100.00
- **Defect ID:** `BUG-001`
- **Defect Title:** Shopping Cart and Checkout Grand Total adds extra \$100.00 to order total
- **Module:** Shopping Cart (`/my-cart/`) & Checkout Details (`/my-cart/?ec_page=checkout_info`)
- **Severity:** Critical
- **Priority:** P1
- **Status:** Open
- **Related Test Case ID:** `TC04` (observed alongside `TC03` and checkout inspection)
- **Environment:** Google Chrome `159.0.8154.58` on macOS, `https://academybugs.com/my-cart/`
- **Description:** The Grand Total (`#ec_cart_total`) calculation on the Shopping Cart and Checkout pages systematically adds an unauthorized `\$100.00` surcharge over `Cart Subtotal + Shipping`.
- **Preconditions:** Cart is empty; product catalog is accessible.
- **Steps to Reproduce:**
  1. Open `https://academybugs.com/store/dnk-yellow-shoes/`.
  2. Click **ADD TO CART** (`\$45.00` unit price).
  3. On `https://academybugs.com/my-cart/`, inspect **Cart Subtotal**, **Shipping**, and **Grand Total** (and repeat after updating quantity to `2`).
- **Expected Result:** For qty `1`, Grand Total should be `\$45.00 + \$7.99 = \$52.99`. For qty `2`, Grand Total should be `\$90.00 + \$7.99 = \$97.99`.
- **Actual Result:** For qty `1`, Grand Total displays **`\$152.99`** (and carries `\$152.99` to `?ec_page=checkout_info`). During Selenium `TC04`, for qty `2` (`Subtotal = \$90.00`, `Shipping = \$7.99`), Grand Total displays **`\$197.99`**.
- **Screenshot / Evidence:**
  - `selenium-framework/screenshots/TC04_CartQuantityAndTotalValidation_FAILURE_20261212_000909.png`
  - `selenium-framework/logs/automation.log` (line 45: `subtotal=$90.00, shipping=$7.99, grandTotal=$197.99 (expected $97.99)`)

---

### BUG-002 — Shopping Cart Rejects Quantity Updates Above 2
- **Defect ID:** `BUG-002`
- **Defect Title:** Product quantity in shopping cart cannot be increased past 2 despite higher max limit and stock
- **Module:** Shopping Cart (`/my-cart/`)
- **Severity:** High
- **Priority:** P1
- **Status:** Open
- **Related Test Case ID:** `TC04` (`TC04_CartQuantityAndTotalValidation`)
- **Environment:** Google Chrome `159.0.8154.58` (Headless), Selenium `4.27.0`, TestNG `7.10.2`
- **Description:** Although **DNK Yellow Shoes** lists `35 Left in Stock` and sets `input.ec_quantity` `max="10"` (`"Maximum purchase amount of 10 is allowed"`), updating quantity to `3` in `/my-cart/` resets the cart back to `2` instead of `3`.
- **Preconditions:** **DNK Yellow Shoes** (`Model 4481370`) is added to cart (`qty = 1`).
- **Steps to Reproduce:**
  1. Navigate to `https://academybugs.com/find-bugs/` and open **DNK Yellow Shoes**.
  2. Click **ADD TO CART** to reach `/my-cart/`.
  3. Click the quantity `+` button twice (setting field to `3`).
  4. Click **UPDATE** (`div.ec_cartitem_update_button`).
- **Expected Result:** Cart quantity should update to `3`, line total to `\$135.00`, and subtotal to `\$135.00`.
- **Actual Result:** Cart reverts `input.ec_quantity` back to **`2`** (`Subtotal = \$90.00`), draws a red highlight outline around the quantity control, and triggers AcademyBugs defect tracking (`expected [3] but found [2]`).
- **Screenshot / Evidence:**
  - `selenium-framework/screenshots/TC04_CartQuantityAndTotalValidation_FAILURE_20261212_000909.png`
  - `reports/extent-reports/ExtentReport.html`

---

### BUG-003 — Manufacturer Link Returns Broken 404 Route
- **Defect ID:** `BUG-003`
- **Defect Title:** Manufacturer link on product detail page navigates to `/stored/extra/...` 404 page
- **Module:** Product Details (`/store/dnk-yellow-shoes/`)
- **Severity:** Medium
- **Priority:** P2
- **Status:** Open
- **Related Test Case ID:** Exploratory verification aligned with `TC02`
- **Environment:** Chrome DevTools DOM inspection & `ab_product.html` source analysis
- **Description:** The manufacturer anchor inside `.ec_details_right .ec_details_manufacturer a` contains a typo (`/stored/` instead of `/store/`), leading to a broken 404 endpoint.
- **Preconditions:** User is viewing a product details page.
- **Steps to Reproduce:**
  1. Open `https://academybugs.com/store/dnk-yellow-shoes/`.
  2. Locate the `Manufacturer:` metadata link below the Add-to-Cart area.
  3. Click the manufacturer link.
- **Expected Result:** Navigates to a valid manufacturer product filter page (`HTTP 200`).
- **Actual Result:** Navigates to `https://academybugs.com/stored/extra/...` returning an HTTP 404 page / `#bug-popup` bug trigger.
- **Screenshot / Evidence:** Observed in downloaded product DOM (`/store/dnk-yellow-shoes/`) and verified in `howToFindIssues.js` (`"the manufacturer link in the product details page is broken"`).

---

### BUG-004 — Lorem Ipsum Placeholder Descriptions & Incorrect Swatch Prompt Label
- **Defect ID:** `BUG-004`
- **Defect Title:** Product descriptions contain untranslated Latin Lorem Ipsum text and Fall Coat displays "Select Shirt Size"
- **Module:** Product Details (`/store/dnk-yellow-shoes/`, `/store/fall-coat/`)
- **Severity:** Medium
- **Priority:** P3
- **Status:** Open
- **Related Test Case ID:** Exploratory verification aligned with `TC02`, `TC06`
- **Environment:** Chrome DOM inspection & `ab_product.html` analysis
- **Description:** Product descriptions contain Latin placeholder text instead of English product copy, and **Fall Coat** renders an option label meant for shirts rather than coats.
- **Preconditions:** Open `/store/dnk-yellow-shoes/` or `/store/fall-coat/`.
- **Steps to Reproduce:**
  1. Open `https://academybugs.com/store/dnk-yellow-shoes/` and read `.ec_details_description_content`.
  2. Open `https://academybugs.com/store/fall-coat/` and read `.ec_details_option_label` above the size swatches.
- **Expected Result:** Genuine English product descriptions tailored to each item, and `"Select Coat Size"` (or `"Select Size"`) on **Fall Coat**.
- **Actual Result:** Description renders `"Nam nec tellus a odio tincidunt auctor a ornare odio. Sed non mauris vitae erat consequat auctor eu in elit..."` and **Fall Coat** displays **`"Select Shirt Size"`**.
- **Screenshot / Evidence:** Verified in live product DOM snapshot and `/tmp/ab_product.html` extraction (`<div class="ec_details_description_tab...">`).

---

### BUG-005 — Dark Grey Jeans Image Offset/Distorted via Inline CSS Padding
- **Defect ID:** `BUG-005`
- **Defect Title:** Dark Grey Jeans catalog thumbnail receives inline `padding-right: 30px` clipping alignment
- **Module:** Product Catalog (`/find-bugs/`)
- **Severity:** Low
- **Priority:** P3
- **Status:** Open
- **Related Test Case ID:** Exploratory verification aligned with `TC01`
- **Environment:** Google Chrome desktop viewport (`1440x900`), `https://academybugs.com/find-bugs/`
- **Description:** Client-side script explicitly modifies the style attribute of the Dark Grey Jeans product card image, creating misaligned whitespace / partial image cutoff compared to sibling product cards.
- **Preconditions:** User visits `/find-bugs/`.
- **Steps to Reproduce:**
  1. Navigate to `https://academybugs.com/find-bugs/`.
  2. Inspect the second product card (**Dark Grey Jeans**, `#ec_product_li_4281370`).
- **Expected Result:** All product thumbnails in the catalog grid align symmetrically with consistent padding.
- **Actual Result:** `customFooter.js` applies `style="padding-right: 30px"` to `#ec_product_image_effect_4281370 .ec_product_image_display_type img`.
- **Screenshot / Evidence:** Directly verified in `customFooter.js` (lines 62–67) and live `/find-bugs/` DOM.

---

### BUG-006 — Sidebar "HOT ITEM" Thumbnail Links to Infinite-Loading Endpoint
- **Defect ID:** `BUG-006`
- **Defect Title:** Hot Item sidebar thumbnail image points to `/anchor-bracelet` causing endless load instead of `/store/heart-bracelet/`
- **Module:** Store Sidebar Widget (`/find-bugs/`, `/store/*`, `/my-cart/`)
- **Severity:** Medium
- **Priority:** P2
- **Status:** Open
- **Related Test Case ID:** Exploratory verification aligned with `TC03`
- **Environment:** Chrome DevTools Accessibility Tree on `/store/dnk-yellow-shoes/` and `/my-cart/`
- **Description:** Under the right sidebar **HOT ITEM** heading, the product title link (**Silver Heart Bracelet**) correctly points to `/store/heart-bracelet/`, whereas the product image link directly above it points to a different broken URL (`/anchor-bracelet`).
- **Preconditions:** Any storefront or cart page displaying the right sidebar.
- **Steps to Reproduce:**
  1. Open `https://academybugs.com/my-cart/`.
  2. In the right sidebar under **HOT ITEM**, click the product thumbnail image.
- **Expected Result:** Thumbnail opens `https://academybugs.com/store/heart-bracelet/`.
- **Actual Result:** Thumbnail links to `https://academybugs.com/anchor-bracelet`, triggering an endless loading spinner defect (`howToFindIssues.js`: `"the product in the Hot Item section keeps loading"`).
- **Screenshot / Evidence:** Observed in Chrome DevTools accessibility snapshots (`link url="https://academybugs.com/anchor-bracelet"` above `link "Silver Heart Bracelet" url="https://academybugs.com/store/heart-bracelet/"`).

---

### BUG-007 — Catalog Pagination Links and Currency Switcher Freeze UI
- **Defect ID:** `BUG-007`
- **Defect Title:** Selecting per-page results (`10`/`50`) or changing currency (`#ec_currency_conversion`) triggers unresponsive freeze/crash popup
- **Module:** Product Catalog Pagination & Sidebar Currency Selector (`/find-bugs/`)
- **Severity:** High
- **Priority:** P2
- **Status:** Open
- **Related Test Case ID:** Exploratory verification aligned with `TC01`
- **Environment:** Google Chrome `159`, `https://academybugs.com/find-bugs/`
- **Description:** Interacting with results-per-page links (`10`, `50`) or switching the store currency dropdown locks user input under `.academy-bug-info-overlay` and triggers bug popups instead of updating catalog state.
- **Preconditions:** User is on `/find-bugs/`.
- **Steps to Reproduce:**
  1. Navigate to `https://academybugs.com/find-bugs/`.
  2. Click `10` or `50` in `span.ec_product_page_perpage` OR select `EUR` / `GBP` in `select#ec_currency_conversion`.
- **Expected Result:** Catalog paginates cleanly or converts displayed prices promptly.
- **Actual Result:** UI freezes under `.academy-bug-info-overlay` and triggers crash modal (`#popmake-4406` / `#bug-popup`).
- **Screenshot / Evidence:** Verified via live DOM inspection and confirmed in `customFooter.js` / `howToFindIssues.js` crash bug definitions.
