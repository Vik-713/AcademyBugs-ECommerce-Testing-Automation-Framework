# Test Plan — STQA Case Study 47 (AcademyBugs)

## 1. Project Overview
This test plan governs the functional UI automation, cross-tool end-to-end verification, defect discovery, and performance testing framework for **AcademyBugs** ([https://academybugs.com/](https://academybugs.com/)), an intermediate e-commerce bug-finding web application built on WordPress and WP EasyCart containing intentionally seeded functional, visual, content, performance, and crash defects.

## 2. Testing Objectives
- Validate core customer journeys including homepage navigation, catalog browsing, product inspection, variation selection, cart management, and checkout progression.
- Implement a clean, maintainable **Selenium WebDriver + TestNG + Page Object Model (POM)** suite covering six core automated scenarios (`TC01`–`TC06`).
- Cross-validate the shopping cart workflow independently using **Cypress** (`CYPRESS-TC01`).
- Detect, reproduce, classify, and evidence real application defects without altering expected assertions to artificially pass.
- Design safe, non-destructive **Apache JMeter** test plans (`JM-01`–`JM-03`) for baseline response measurement and controlled mock capacity evaluation.
- Integrate execution reporting (**ExtentReports**), failure screenshots, structured **Log4j2** logs, an end-to-end **Requirements Traceability Matrix (RTM)**, and a runnable **Jenkins** CI/CD pipeline.

## 3. Scope of Testing
### In-Scope Features
- Primary navigation from Homepage (`/`) to Find Bugs Store (`/find-bugs/`).
- Product listing grid display (`18` catalog products), sorting (`select#sortfield`), and routing to Product Details (`/store/<slug>/`).
- Product information accuracy: title, product image rendering (`naturalWidth > 0`), pricing, SKU/model number, stock count, and description presence.
- Product option/swatch variation selection (`ul.ec_details_swatches`, e.g., **Fall Coat** sizes).
- Shopping cart operations (`/my-cart/`): Add to Cart, quantity update & total calculation check, and item removal (`div.ec_cartitem_delete`).
- Verified read-only HTTP GET performance endpoints (`/`, `/find-bugs/`, `/store/dnk-yellow-shoes/`, `/store/fall-coat/`, `/my-cart/`).

## 4. Out-of-Scope Items
- Completing real financial card transactions or order placement past the guest checkout details screen (`?ec_page=checkout_info`), as no payment gateway sandbox credentials are provided.
- Fixing or modifying the live `academybugs.com` application code or database.
- Running high-concurrency stress/DoS traffic against the public `academybugs.com` domain (stress tests are strictly bound to the local mock server).
- WordPress administrator backend features (`/wp-admin/` dashboards).

## 5. Testing Strategy
The framework uses a multi-layered QA pyramid:
1. **Manual Exploratory Testing:** Live DOM, network, and script analysis documented in [website-exploration.md](website-exploration.md).
2. **Selenium WebDriver Regression Suite:** 6 TestNG scenarios organized across `NavigationTests`, `ProductTests`, and `CartTests`, following POM encapsulation and generating HTML ExtentReports + failure PNGs.
3. **Cypress E2E Verification:** Independent modern JavaScript runner (`CYPRESS-TC01`) validating catalog-to-cart workflows with automatic retryability.
4. **Apache JMeter Performance Plans:** Three parameterizable `.jmx` plans covering Baseline (`JM-01`), Load (`JM-02`), and Local Mock Stress (`JM-03`).
5. **CI/CD Automation:** Declarative `Jenkinsfile` orchestrating test stages and archiving reports/screenshots/logs on pass or failure.

## 6. Testing Environment
| Component | Specification |
| :--- | :--- |
| **Operating System** | macOS (Darwin / Apple Silicon `aarch64`) |
| **Browser** | Google Chrome `159.0.8154.58` (Headless & Headed) |
| **Java JDK** | Java `17.0.13` (LTS) |
| **Build Tool** | Apache Maven `3.10.1` |
| **Node.js / npm** | Node.js `v26.0.0`, npm `11.12.1` |
| **Target Host (Functional)** | `https://academybugs.com/` |
| **Target Host (Load/Stress)** | Local controlled mock `http://127.0.0.1:8089` (optional staging) |

## 7. Tools and Technologies
- **UI Automation (Primary):** Java 17, Selenium WebDriver `4.27.0` (with built-in Selenium Manager), TestNG `7.10.2`
- **Reporting & Logging:** ExtentReports `5.1.2` (`ExtentSparkReporter`), Apache Log4j2 `2.24.3`
- **UI Automation (Secondary):** Cypress `^16.5.1` (JavaScript)
- **Performance Testing:** Apache JMeter `.jmx` (`5.6.3` schema) + Node.js mock staging server
- **Documentation & Tracking:** Markdown, CSV (`traceability-matrix.csv`), HTML ExtentReport
- **CI/CD:** Jenkins Declarative Pipeline (`Jenkinsfile`)

## 8. Functional Testing Approach
- Each TestNG test executes independently inside a fresh browser session initialized in `BaseTest.@BeforeMethod` and torn down cleanly in `@AfterMethod(alwaysRun = true)`.
- Dynamic modals (Complianz Cookie Consent and AcademyBugs Tutorial TourTip) are handled centrally in `BasePage.suppressAndDismissOverlays()` so test scripts stay focused on business assertions.
- Tests assert true expected e-commerce rules (e.g., expected quantity updates and `Grand Total = Subtotal + Shipping`), allowing genuine application defects to fail transparently with screenshot proof.

## 9. UI Automation Approach
- Strict **Page Object Model**: All selectors (`By`) and browser interactions remain inside `HomePage`, `ProductPage`, `CartPage`, and `CheckoutPage`; test methods express readable user actions and explicit TestNG assertions.
- **Resilience to Responsive Duplicates & Slow CDNs:**
  - `DriverFactory` sets `PageLoadStrategy.NONE` to avoid hangs on unreachable external CDN scripts (`cdn.polyfill.io`), paired with explicit DOM + `jQuery.isReady` waits in `WaitUtil`.
  - `WaitUtil.waitForFirstVisible` inspects matching candidates and selects the visible desktop element, avoiding hidden mobile blocks earlier in DOM order.

## 10. Performance Testing Approach
- All JMeter `.jmx` plans target verified `HTTP GET` pages with realistic think times (`ConstantTimer`) and explicit assertions (`ResponseAssertion` HTTP 200 / body text checks, plus `DurationAssertion` SLAs).
- `baseline-test.jmx` uses a conservative `2`-user footprint against `academybugs.com`; `load-test.jmx` and `stress-test.jmx` default strictly to `127.0.0.1:8089` (`jmeter/mock-server/server.js`) to prevent public server overload.

## 11. Entry Criteria
- Target URL (`https://academybugs.com/`) reachable over HTTPS during functional execution.
- Website exploration completed and verified selectors documented.
- Java 17, Maven 3+, Google Chrome, and Node.js verified in workspace.
- Framework dependencies compiled with zero compiler errors.

## 12. Exit Criteria
- All 6 Selenium TestNG scenarios and 1 Cypress scenario implemented and executed against live AcademyBugs.
- ExtentReport HTML, Log4j2 execution logs, and failure screenshots generated cleanly.
- Genuine application defects reproduced, logged, and mapped in `defect-report.md` and `traceability-matrix.csv`.
- All 3 JMeter `.jmx` plans created, XML-validated, and documented with safe non-GUI execution commands (with actual run limits honestly disclosed).
- Complete project documentation, Jenkinsfile, and completion report reviewed for consistency.

## 13. Risks and Limitations
| Risk / Limitation | Impact | Mitigation Strategy |
| :--- | :--- | :--- |
| Public site references external `cdn.polyfill.io` | Browser `load` event stalls up to 45s | Configure `PageLoadStrategy.NONE` in Selenium + `pageLoadTimeout=60000` / request guards in Cypress |
| Intentionally seeded functional & UI bugs | Certain workflows (quantity > 2, totals, pagination) fail expected business rules | Keep strict assertions; capture failure screenshots, document bugs in `defect-report.md` |
| Shared public demo cart state per session | Cross-test cart pollution if reusing browser sessions | Create isolated Chrome session per `@Test` method via `@BeforeMethod` / `@AfterMethod` |
| Local `jmeter` and `jenkins` binaries absent | Live JMeter load runs and live Jenkins job execution cannot execute locally | Validate `.jmx` XML structure, provide local mock server, document Jenkins plugins & pipeline usage clearly |
