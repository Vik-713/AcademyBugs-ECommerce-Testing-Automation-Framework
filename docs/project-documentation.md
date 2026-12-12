# AcademyBugs STQA Framework — Technical Architecture Documentation

## 1. Architecture Overview
This repository separates UI automation (**Selenium Java** & **Cypress JS**), performance testing (**Apache JMeter**), CI/CD orchestration (**Jenkinsfile**), and QA documentation (**docs/**) into independent modules while sharing standardized test IDs (`TC01`–`TC06`, `CYPRESS-TC01`, `JM-01`–`JM-03`).

---

## 2. Selenium Framework Design (`selenium-framework/`)

### 2.1 Configuration & Driver Lifecycle
- **`ConfigReader`** ([ConfigReader.java](../selenium-framework/src/main/java/framework/utilities/ConfigReader.java)): Loads `src/test/resources/config.properties`, supports `-D` JVM property overrides (such as `-Dheadless=false` or `-Dbrowser=firefox`), and resolves module-relative paths whether Maven runs from root or from `selenium-framework/`.
- **`DriverFactory`** ([DriverFactory.java](../selenium-framework/src/main/java/framework/utilities/DriverFactory.java)): Uses `ThreadLocal<WebDriver>` to launch Chrome or Firefox cleanly via Selenium 4 Manager. Configures `PageLoadStrategy.NONE` so unresponsive third-party CDN assets do not freeze browser startup or page navigation.
- **`BaseTest`** ([BaseTest.java](../selenium-framework/src/main/java/framework/base/BaseTest.java)): Creates a fresh browser session before each `@Test` (`@BeforeMethod`) and guarantees teardown (`@AfterMethod(alwaysRun = true)`), preventing cookie or cart state leakage between tests.

### 2.2 Synchronization & Overlay Handling
- **`WaitUtil`** ([WaitUtil.java](../selenium-framework/src/main/java/framework/utilities/WaitUtil.java)): Replaces arbitrary `Thread.sleep()` calls with explicit `WebDriverWait` helpers:
  - `waitForDomAndJQueryReady()`: Confirms interactive/complete `document.readyState` and `jQuery.isReady`.
  - `waitForFirstVisible(By)` & `waitForFirstClickable(By)`: Iterates across candidate elements and selects the first displayed match, overcoming WP EasyCart's hidden mobile containers rendered earlier in DOM order.
- **`BasePage`** ([BasePage.java](../selenium-framework/src/main/java/framework/base/BasePage.java)): Centralizes `suppressAndDismissOverlays()` (closing `#cc-window` cookie banners and `.TourTip`/`#TourTip0` tour modals), `ElementClickInterceptedException` recovery, currency parsing via `BigDecimal`, and DOM property/attribute lookups.

### 2.3 Page Object Classes
| Class | URL Scope | Responsibilities |
| :--- | :--- | :--- |
| **`HomePage`** | `/` and `/find-bugs/` | Opens homepage, verifies navigation menu & bug example cards, routes to catalog, counts products (`18`), sorts products, and opens product details. |
| **`ProductPage`** | `/store/<slug>/` | Verifies desktop-scoped title, price, SKU, stock, description, natural image width, size swatch selection (`ec_selected`), quantity stepper, and **ADD TO CART**. |
| **`CartPage`** | `/my-cart/` | Waits for asynchronous cart container hydration, verifies row presence, unit/line pricing, subtotal/shipping/grand total math, executes quantity updates with Ajax completion wait, deletes items via `div.ec_cartitem_delete`, and navigates to checkout. |
| **`CheckoutPage`** | `/my-cart/?ec_page=checkout_info` | Encapsulates billing, contact email, checkout totals, and shipping progression triggers when guest checkout details are inspected. |

### 2.4 Reporting, Screenshots & Logging
- **`ScreenshotUtil`** ([ScreenshotUtil.java](../selenium-framework/src/main/java/framework/utilities/ScreenshotUtil.java)): Saves PNG captures on failure inside `selenium-framework/screenshots/` named `<testMethodName>_FAILURE_<yyyyMMdd_HHmmss>.png`.
- **`ExtentManager`** ([ExtentManager.java](../selenium-framework/src/main/java/framework/listeners/ExtentManager.java)) & **`TestListener`** ([TestListener.java](../selenium-framework/src/main/java/framework/listeners/TestListener.java)): Implements `ITestListener` hooks (`onStart`, `onTestStart`, `onTestSuccess`, `onTestFailure`, `onTestSkipped`, `onFinish`) to build a standalone HTML report at `reports/extent-reports/ExtentReport.html` with relative links to failure screenshots so visual evidence renders offline cleanly.
- **Log4j2 (`src/test/resources/log4j2.xml`)**: Emits structured `INFO`/`WARN`/`ERROR`/`DEBUG` step logs to console and `selenium-framework/logs/automation.log`.

---

## 3. Cypress E2E Architecture (`cypress-framework/`)
- Configures `baseUrl: 'https://academybugs.com'`, `defaultCommandTimeout: 15000`, `pageLoadTimeout: 60000`, and automatic failure screenshots in `cypress.config.js`.
- Provides `cy.dismissOverlays()` in `cypress/support/commands.js` to clear Tutorial/Cookie overlays cleanly.
- `cypress/e2e/cart.cy.js` (`CYPRESS-TC01`) reads structured expected data from `cypress/fixtures/products.json` and exercises full UI navigation from `/` to `/find-bugs/`, `/store/dnk-yellow-shoes/`, and `/my-cart/`.

---

## 4. Apache JMeter & Local Mock Staging (`jmeter/`)
- Three standalone `.jmx` plans isolate Baseline (`JM-01`), Controlled Load (`JM-02`), and Stress Capacity (`JM-03`) workloads using UDV property overrides (`-Jhost`, `-Jport`, `-Jprotocol`, `-Jthreads`, `-Jrampup`, `-Jloops`).
- `jmeter/mock-server/server.js` provides a zero-dependency Node.js HTTP target on `http://127.0.0.1:8089` mimicking concurrent queuing delays cleanly without sending stress bursts against `academybugs.com`.

---

## 5. Jenkins CI/CD Pipeline (`Jenkinsfile`)
- Defines 8 clear pipeline stages (`Checkout`, `Environment Setup`, `Selenium Tests`, `Cypress Tests`, `JMeter Tests`, `Report Generation`, `Archive Artifacts`, `Final Result`).
- Uses `catchError(buildResult: 'UNSTABLE', stageResult: 'FAILURE')` on test stages so genuine bug exposures (such as `TC04`) mark the pipeline `UNSTABLE` while allowing report generation and `post { always }` artifact archiving to preserve screenshots, ExtentReports, and Log4j2 logs.
