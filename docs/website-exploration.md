# AcademyBugs Website Exploration & Analysis

**Target Application:** [AcademyBugs.com](https://academybugs.com/)  
**Date Explored:** 2026-12-11  
**Platform Stack:** WordPress + Square Theme + WP EasyCart (`ec-store`) + Custom Bug Simulation Scripts (`howToFindIssues.js`, `customFooter.js`)  

---

## 1. Pages Explored & Navigation Paths

| Page | URL | Page Title | Primary Purpose & Navigation Path |
| :--- | :--- | :--- | :--- |
| **Homepage (Examples of Bugs)** | `https://academybugs.com/` | `AcademyBugs.com – Academy Bugs` | Landing page showcasing 6 interactive bug examples (`a.example-tile-div`), bug-finding tour modal (`TourTip0`), and top navigation bar (`#menu-primary-menu`). |
| **Product Catalog (Find Bugs)** | `https://academybugs.com/find-bugs/` | `Find Bugs – AcademyBugs.com` | Reached by clicking **Find Bugs** (`#menu-item-561 a`) in the primary navigation. Displays 18 e-commerce products, sorting (`select#sortfield`), results-per-page selector, and sidebar widgets. |
| **Product Details (e.g., DNK Yellow Shoes)** | `https://academybugs.com/store/dnk-yellow-shoes/` | `DNK Yellow Shoes – AcademyBugs.com` | Reached by clicking product card title/image on `/find-bugs/`. Displays price, model number, stock count, description tabs, manufacturer link, quantity stepper, and **ADD TO CART** button. |
| **Product Details with Variations (Fall Coat)** | `https://academybugs.com/store/fall-coat/` | `Fall Coat – AcademyBugs.com` | Reached via product catalog. Features swatch variations (`ul.ec_details_swatches > li.ec_details_swatch`) alongside price, description, and cart controls. |
| **Shopping Cart** | `https://academybugs.com/my-cart/` | `My Cart – AcademyBugs.com` | Reached via form POST when clicking **ADD TO CART** on a product detail page, via the **CHECKOUT NOW** button after AJAX add-to-cart on `/find-bugs/`, or direct URL. Loads cart table dynamically inside `#wpeasycart_cart_holder`. |
| **Checkout Details** | `https://academybugs.com/my-cart/?ec_page=checkout_info` | `My Cart – AcademyBugs.com` | Multi-step checkout workflow (`SHOPPING CART` → `CHECKOUT DETAILS` → `SUBMIT PAYMENT`) reached by clicking `CHECKOUT` (`a.ec_cart_button_checkout`) on `/my-cart/`. Exposes guest billing, contact email, shipping toggle, coupon/gift card summary, and `CONTINUE TO SHIPPING`. |
| **Other Navigation Pages** | `/types/`, `/report-bugs/`, `/ai-evaluation-bot/` | `Types of Bugs`, `Report Bugs`, `AI Testing Bot` | Auxiliary AcademyBugs pages in `#menu-primary-menu` for bug classification, scoring user-discovered bugs, and AI evaluation exercises. |

### Initial Overlays & Modals Handling
- **Complianz Cookie Banner:** `#cc-window` with Accept (`#cc-window a.cc-btn.cc-save.cc-allow`) and Functional-only/Dismiss (`#cc-window a.cc-btn.cc-dismiss`).
- **Guided Tour Popup:** On initial visits to `/` (when `localStorage.getItem('tutorial-first-display')` is unset), `jQuery.tourTip.start()` launches `.TourTip` / `#TourTip0`, closable via `.TourTip .pum-close, #TourTip0 .popmake-close`.
- **Intentionally Seeded Bug Modals:** Clicking or triggering seeded bugs opens overlays such as `#bug-popup` (`span#close-popup`, `button#submit-popup`), `#bugreportPopup`, `#popmake-4406`, `#popmake-4434`, or a 5-second loading blocker `.academy-bug-info-overlay`.

---

## 2. Application Functionality

1. **Navigation & Storefront Discovery:**  
   The top navigation menu (`#menu-primary-menu`) provides consistent links across all pages:
   - `Examples of Bugs` (`#menu-item-5906 a` → `/`)
   - `Types of Bugs` (`#menu-item-1024 a` → `/types/`)
   - `Find Bugs` (`#menu-item-561 a` → `/find-bugs/`)
   - `Report Bugs` (`#menu-item-5687 a` → `/report-bugs/`)
   - `AI Testing Bot` (`#menu-item-7799 a` → `/ai-evaluation-bot/`)
2. **Product Catalog (`/find-bugs/`):**  
   Displays **all 18 products** (`span.ec_product_page_showing` → `"Showing all 18 results"`) in `ul#ec_store_product_list > li.ec_product_li`:
   - Supports sorting via `select#sortfield` (`Default Sorting`, `Price Low-High`, `Price High-Low`, `Title A-Z`, `Title Z-A`, `Newest`, `Oldest`, `Best Rating`, `Most Viewed`).
   - Supports hover/AJAX **ADD TO CART** (`model_number` 4481370, 4281370, 4781370, etc.), which calls `POST /wp-admin/admin-ajax.php` and reveals a `CHECKOUT NOW` link (`a.ec_added_to_cart_button`).
   - Pagination links (`span.ec_product_page_perpage > a` with values `10`, `25`, `50`) are rendered above the grid.
3. **Product Details (`/store/<slug>/`):**  
   Displays product title, unit/sale price, SKU/Model Number, stock left (`35 Left in Stock` for DNK Yellow Shoes), manufacturer link, social share buttons, short & tabbed description, quantity controls (`min="1"`, `max="10"`), optional swatches (`ul.ec_details_swatches`), and **ADD TO CART** form submission (`POST /my-cart/`).
4. **Shopping Cart (`/my-cart/`):**  
   Cart state is maintained via session/cookie (`ec_cart_id`) and rendered asynchronously in `#wpeasycart_cart_holder`:
   - Item rows (`tr.ec_cartitem_row`) show remove icon (`div.ec_cartitem_delete`), thumbnail, product title link (`a.ec_cartitem_title`), unit price (`td.ec_cartitem_price`), quantity stepper (`input.ec_minus`, `input.ec_quantity`, `input.ec_plus`), **UPDATE** trigger (`div.ec_cartitem_update_button`), and line total (`td.ec_cartitem_total`).
   - Totals panel displays Cart Subtotal (`#ec_cart_subtotal`), Shipping (`#ec_cart_shipping`, e.g., `$7.99`), and Grand Total (`#ec_cart_total`).
   - Empty cart state displays `.ec_cart_empty` with a button to return to the store.
5. **Checkout Details (`/my-cart/?ec_page=checkout_info`):**  
   Supports guest checkout details entry (`select#ec_cart_billing_country`, `input#ec_cart_billing_first_name`, `last_name`, `address`, `city`, `state`, `zip`, `phone`, `input#ec_contact_email`, `input#ec_contact_email_retype`), conditional toggles (`input#ec_login_selector`, `input#ec_shipping_selector`, `input#ec_create_account_selector`), promo code widgets (`input#ec_coupon_code`, `input#ec_gift_card`), and `CONTINUE TO SHIPPING` (`input.ec_cart_button.ec_checkout_details_submit`).

---

## 3. Important Verified UI Elements & Locators

### Global Navigation & Overlays
| Element | Verified Selector | Notes |
| :--- | :--- | :--- |
| Cookie Accept Button | `#cc-window a.cc-btn.cc-save.cc-allow` | Complianz consent banner |
| Cookie Dismiss Button | `#cc-window a.cc-btn.cc-dismiss` | Alternate consent dismissal |
| Tour Modal Close | `.TourTip .pum-close, #TourTip0 .popmake-close` | Appears on `/` first visit |
| Nav: Examples of Bugs | `#menu-item-5906 a` | `https://academybugs.com/` |
| Nav: Find Bugs | `#menu-item-561 a` | `https://academybugs.com/find-bugs/` |
| Generic Bug Result Modal | `div#bug-popup`, `span#close-popup` | Opened dynamically by bug scripts |
| Crash Overlay Spinner | `.academy-bug-info-overlay` | Rendered during simulated freezes |

### Product Catalog (`/find-bugs/`)
| Element | Verified Selector | Notes |
| :--- | :--- | :--- |
| Results Counter | `span.ec_product_page_showing` | Displays `"Showing all 18 results"` |
| Sort Dropdown | `select#sortfield` | Options `0`..`8` |
| Per-Page Links | `span.ec_product_page_perpage > a` | Values `10`, `25` (`a.ec_selected`), `50` |
| Product Cards | `ul#ec_store_product_list > li.ec_product_li` | 18 cards; ID `#ec_product_li_<model>` |
| Product Title Link | `h3.ec_product_title_type1 > a` | Navigates to `/store/<slug>/` |
| Product Card Add-to-Cart | `#ec_product_li_<model> > .ec_product_type1 > .ec_product_addtocart_container .ec_product_addtocart a:not(.ec_added_to_cart_button)` | Avoids duplicate hidden `.ec_product_meta_type6` sibling |
| Product Card Checkout Now | `#ec_product_li_<model> a.ec_added_to_cart_button` | Appears after AJAX add-to-cart |
| Dark Grey Jeans Image | `#ec_product_image_effect_4281370 .ec_product_image_display_type img` | Inline `padding-right: 30px` defect |

### Product Detail Page (`/store/<slug>/`)
> **Note:** WP EasyCart renders a hidden `.ec_details_mobile_title_area` earlier in DOM order. Desktop automation must scope locators inside `.ec_details_right`.

| Element | Verified Selector | Notes |
| :--- | :--- | :--- |
| Product Title | `.ec_details_right h1.ec_details_title` | e.g., `DNK Yellow Shoes`, `Fall Coat` |
| Regular Price | `.ec_details_right .ec_details_price span.ec_product_price` | e.g., `$45.00` |
| Sale Price (if on sale) | `.ec_details_right .ec_details_price span.ec_product_sale_price` | Present on sale items |
| Main Product Image | `.ec_details_main_image img` | Visible `complete && naturalWidth > 0` |
| Model Number | `.ec_details_right .ec_details_model_number` | e.g., `Model Number: 4481370` |
| Stock Count | `.ec_details_right .ec_details_stock_total` | e.g., `35 Left in Stock` |
| Option Label (Variations) | `.ec_details_right .ec_details_option_label` | Reads `"Select Shirt Size"` on Fall Coat |
| Option Swatches | `.ec_details_right ul.ec_details_swatches li.ec_details_swatch` | Selected `li` receives class `ec_selected`; `img` holds size in `title` attribute |
| Quantity Input | `.ec_details_right .ec_details_quantity input.ec_quantity` | `min="1"`, `max="10"` |
| Quantity Minus / Plus | `.ec_details_right .ec_details_quantity input.ec_minus` / `input.ec_plus` | Stepper controls |
| Add to Cart Submit | `.ec_details_right .ec_details_add_to_cart input[type='submit']` | Submits `POST /my-cart/` |
| Manufacturer Link | `.ec_details_right .ec_details_manufacturer a` | Points to broken `/stored/extra/...` URL |
| Description Container | `.ec_details_description_content` / `.ec_details_right .ec_details_description` | Contains Latin placeholder text |
| Currency Selector (Sidebar) | `select#ec_currency_conversion` | Triggers freeze overlay on change |
| Sidebar Hot Item Image Link | `#ec_product_widget_item .ec_product_widget_images a` | Points to `/anchor-bracelet` |

### Shopping Cart (`/my-cart/`) & Checkout Details (`/my-cart/?ec_page=checkout_info`)
| Element | Verified Selector | Notes |
| :--- | :--- | :--- |
| Cart Rows | `tr.ec_cartitem_row` | Wait inside `#wpeasycart_cart_holder` |
| Empty Cart Banner | `.ec_cart_empty` | Displayed when cart has 0 items |
| Remove Item Icon | `tr.ec_cartitem_row td:first-child > div.ec_cartitem_delete` | Non-semantic `div` (`id="ec_cartitem_delete_<id>"`, `onclick`) |
| Cart Product Title | `tr.ec_cartitem_row a.ec_cartitem_title` | Product link & text |
| Cart Unit Price | `tr.ec_cartitem_row td.ec_cartitem_price` | Formatted currency string |
| Cart Quantity Input | `tr.ec_cartitem_row input.ec_quantity` | Live value in DOM property `value` |
| Cart `+` / `-` Buttons | `tr.ec_cartitem_row input.ec_plus` / `input.ec_minus` | Adjust quantity locally |
| Cart Update Button | `tr.ec_cartitem_row div.ec_cartitem_update_button` | Label `UPDATE`; triggers AJAX cart update |
| Cart Line Total | `tr.ec_cartitem_row td.ec_cartitem_total` | Expected: `unitPrice * qty` |
| Cart Subtotal | `#ec_cart_subtotal` | e.g., `$45.00` |
| Cart Shipping | `#ec_cart_shipping` | e.g., `$7.99` |
| Cart Grand Total | `#ec_cart_total` | Observed `$152.99` instead of `$52.99` |
| Checkout Button | `a.ec_cart_button_checkout` | Href `/my-cart/?ec_page=checkout_info` |
| Checkout Form Inputs | `select#ec_cart_billing_country`, `input#ec_cart_billing_first_name`, `input#ec_cart_billing_last_name`, `input#ec_cart_billing_address`, `input#ec_cart_billing_city`, `input#ec_cart_billing_state`, `input#ec_cart_billing_zip`, `input#ec_cart_billing_phone`, `input#ec_contact_email`, `input#ec_contact_email_retype` | Guest billing & contact controls |
| Continue to Shipping | `input.ec_cart_button.ec_checkout_details_submit` | Submits checkout step 1 |

---

## 4. Normal Behaviour vs. Intentionally Seeded Defects Observed

Normal e-commerce flows that function reliably on AcademyBugs:
- Navigating from `/` to `/find-bugs/` via `#menu-item-561 a`, sorting products via `select#sortfield`, opening product detail pages, selecting swatches (`ul.ec_details_swatches > li.ec_details_swatch`), adding items to cart (`ADD TO CART`), viewing line items in `/my-cart/`, removing items via `div.ec_cartitem_delete`, and opening checkout details (`?ec_page=checkout_info`).

Verified intentionally seeded defects observed during live inspection and cross-checked with AcademyBugs client scripts (`customFooter.js` and `howToFindIssues.js`):

| Observed Defect | Category | Expected Behaviour | Actual Observed Behaviour |
| :--- | :--- | :--- | :--- |
| **Cart Grand Total adds +\$100.00** | Functional | With Subtotal `\$45.00` and Shipping `\$7.99`, Grand Total should equal `\$52.99` (`subtotal + shipping`). | Grand Total renders as `\$152.99` (always inflated by `+\$100.00`). |
| **Cart Quantity cannot be updated past 2** | Functional | Setting quantity to `3` (within `max="10"` and `35 Left in Stock`) and clicking `UPDATE` should update quantity to `3` and recalculate totals. | Cart snaps quantity back to `2` and displays `#bug-popup` ("product quantity cannot be increased past 2"). |
| **Pagination Links (`10` / `50`) Crash** | Crash / Functional | Clicking `10` or `50` in `span.ec_product_page_perpage` should repaginate the 18 catalog items cleanly. | Clicking results-per-page triggers unresponsive freeze overlay and opens `#bug-popup`. |
| **Dark Grey Jeans Image Cropped/Padded** | Visual | Product thumbnail in catalog grid should render symmetrically aligned without clipping. | `customFooter.js` injects inline `style="padding-right: 30px"` on `#ec_product_image_effect_4281370 ... img`. |
| **Manufacturer Link Returns 404** | Functional | Clicking the manufacturer name on product details should open a valid manufacturer/brand page. | URL contains `/stored/extra/...` typo and returns HTTP 404 + `#bug-popup`. |
| **Sidebar Hot Item Infinite Loading Link** | Performance | Clicking the thumbnail under `HOT ITEM` (`Silver Heart Bracelet`) should open `/store/heart-bracelet/`. | Image anchor points to `/anchor-bracelet`, causing endless spinner / broken navigation. |
| **Lorem Ipsum Product Descriptions & Wrong Option Label** | Content | Product descriptions should be in English describing the product; Fall Coat size prompt should match product type. | Descriptions contain `"Nam nec tellus a odio tincidunt..."` (Lorem Ipsum), and `Fall Coat` displays `"Select Shirt Size"`. |
| **Currency Switcher Freezes Page** | Crash | Changing currency in `select#ec_currency_conversion` should convert catalog/product prices promptly. | Changing currency blocks interaction with `.academy-bug-info-overlay` for ~5s before triggering `#popmake-4406`. |

---

## 5. Automation Feasibility & Test Scenarios

Because AcademyBugs is an e-commerce bug-finding application, automation scenarios must verify core flows cleanly **without hiding real application defects**:

1. **Selenium TC01 (`NavigationTests`):** Navigate `/` → Find Bugs catalog (`/find-bugs/`) → verify product listing (18 items) → open `DNK Yellow Shoes` detail page and validate navigation. *(Expected: Pass)*
2. **Selenium TC02 (`ProductTests`):** Navigate to `/store/dnk-yellow-shoes/` → validate product title, loaded image (`naturalWidth > 0`), unit price (`$45.00`), SKU (`4481370`), stock status, and description text. *(Expected: Pass — or logs/flags content localization finding cleanly while verifying core product data)* — wait: let's keep assertions strict on functional/data presence AND check whether description text is non-English or let's verify exact expectations in `TC02` (Title, Image, Price, Model Number, Stock).
3. **Selenium TC03 (`CartTests`):** Navigate to `/store/dnk-yellow-shoes/` → click `ADD TO CART` → verify redirect to `/my-cart/` and presence of `DNK Yellow Shoes` with price `$45.00` and quantity `1`. *(Expected: Pass)*
4. **Selenium TC04 (`CartTests`):** Add `DNK Yellow Shoes` to cart → set quantity to `3` (valid within `max="10"` and `35 Left in Stock`) → click `UPDATE` → assert displayed quantity equals `3` and Grand Total equals `Subtotal + Shipping`. *(Expected: **HONEST FAIL** exposing real seeded cart quantity cap at `2` and `+$100.00` grand total defect, generating failure screenshot & ExtentReport evidence.)*
5. **Selenium TC05 (`CartTests`):** Add `DNK Yellow Shoes` to cart → click `div.ec_cartitem_delete` on `/my-cart/` → verify product row is removed and `.ec_cart_empty` state appears. *(Expected: Pass)*
6. **Selenium TC06 (`ProductTests`):** Navigate to `/store/fall-coat/` → verify product variation UI (`ul.ec_details_swatches > li.ec_details_swatch`), select `"Medium"` size swatch (`img[title="Medium"]`), verify `.ec_selected` active class is applied on that swatch, verify option selection persists on UI / add to cart. *(Expected: Pass)*
7. **Cypress `CYPRESS-TC01` (`cypress/e2e/cart.cy.js`):** Full E2E flow `/` → `/find-bugs/` → open product → verify details → add to cart → verify `/my-cart/` contents and checkout link (`?ec_page=checkout_info`).
8. **JMeter Performance Plans (`baseline-test.jmx`, `load-test.jmx`, `stress-test.jmx`):** Target verified read-only endpoints (`/`, `/find-bugs/`, `/store/dnk-yellow-shoes/`, `/my-cart/`) with strict concurrency limits against public host (or controlled local mock server for load/stress capacity runs).

---

## 6. Limitations Encountered

1. **Third-Party CDN Stall (`cdn.polyfill.io`):** HTML pages reference `https://cdn.polyfill.io/v2/polyfill.min.js`, which frequently hangs TCP/TLS connections and stalls Selenium's default `NORMAL`/`EAGER` page load strategy for 30–45s. Mitigated via `PageLoadStrategy.NONE` combined with explicit `document.readyState` and `jQuery.isReady` waits.
2. **Duplicate Responsive DOM Elements:** WP EasyCart renders hidden mobile (`ec_details_mobile_title_area`) and grid (`ec_product_meta_type6`) containers before desktop controls. Locators must scope to desktop wrappers (`.ec_details_right`, `.ec_product_type1`) and helper waits must locate the first visible matching element.
3. **Dynamic WordPress / Ajax Cart Hydration:** `/my-cart/` renders rows asynchronously inside `#wpeasycart_cart_holder`, and quantity updates trigger asynchronous POST/AJAX calls that only settle after a brief DOM replacement. Explicit wait helpers must wait for row visibility or `.ec_cart_empty`.
4. **No Live Payment Gateway Completion:** `/my-cart/?ec_page=checkout_info` renders real billing and contact checkout inputs (`CheckoutPage`), which proceed to `CONTINUE TO SHIPPING`, but AcademyBugs does not provide live payment card processing for end-to-end order placement.
5. **Public Site Load-Testing Constraints & Missing Local Binaries:** `jmeter` and `jenkins` CLI binaries are not pre-installed in the test machine environment, and aggressive load/stress traffic must not be directed at public `academybugs.com`. JMeter `.jmx` scenarios are validated structurally and documented for both safe baseline checks and controlled local mock execution (`jmeter/mock-server/`).
