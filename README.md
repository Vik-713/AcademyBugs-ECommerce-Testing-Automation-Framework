# STQA Case Study 47 — AcademyBugs E-Commerce Bug-Finding & Test Automation Framework

A multi-tool Software Testing and Quality Assurance (STQA) framework covering exploratory defect analysis, **Selenium WebDriver (Java + TestNG + POM)** automation, **Cypress** E2E validation, **Apache JMeter** performance test plans, **ExtentReports**, automatic failure screenshots, **Log4j2** logging, traceability documentation, and **Jenkins CI/CD**.

**Target Application:** [https://academybugs.com/](https://academybugs.com/)  
**Case Study Level:** Intermediate  

---

## Technology Stack

| Layer | Technology / Version |
| :--- | :--- |
| **Primary UI Automation** | Java `17.0.13`, Selenium WebDriver `4.27.0`, TestNG `7.10.2`, Maven `3.10.1` |
| **Secondary UI Automation** | JavaScript, Node.js `v26.0.0`, Cypress `16.5.1` |
| **Reporting & Logging** | ExtentReports `5.1.2` (`ExtentSparkReporter`), Apache Log4j2 `2.24.3` |
| **Performance Testing** | Apache JMeter `.jmx` (`5.6.3` schema) + Node.js Controlled Mock Server (`jmeter/mock-server/server.js`) |
| **CI/CD Orchestration** | Jenkins Declarative Pipeline (`Jenkinsfile`) |
| **Browser** | Google Chrome `159.0.8154.58` (managed automatically by Selenium 4 Manager) |

---

## Project Architecture

```text
STQA_CaseStudy-47/
├── selenium-framework/               # Java + Maven + TestNG + POM framework
│   ├── pom.xml
│   ├── testng.xml
│   ├── src/main/java/framework/
│   │   ├── base/                     # BasePage, BaseTest
│   │   ├── listeners/                # ExtentManager, TestListener
│   │   ├── pages/                    # HomePage, ProductPage, CartPage, CheckoutPage
│   │   └── utilities/                # ConfigReader, DriverFactory, WaitUtil, ScreenshotUtil
│   ├── src/test/java/tests/          # NavigationTests, ProductTests, CartTests (6 scenarios)
│   ├── src/test/resources/           # config.properties, log4j2.xml
│   ├── logs/                         # Runtime Log4j2 log (automation.log)
│   ├── screenshots/                  # Failure PNG captures with timestamps
│   └── test-output/                  # Surefire & TestNG XML/HTML reports
│
├── cypress-framework/                # Cypress JavaScript E2E framework
│   ├── cypress/e2e/cart.cy.js        # CYPRESS-TC01 workflow spec
│   ├── cypress/fixtures/products.json
│   ├── cypress/support/              # Custom overlay helpers & exception guard
│   ├── scripts/run-cypress.js        # Clears ELECTRON_RUN_AS_NODE cleanly for IDE launches
│   ├── cypress.config.js
│   ├── package.json
│   └── README.md
│
├── jmeter/                           # Performance & Load Testing module
│   ├── scenarios/                    # baseline-test.jmx, load-test.jmx, stress-test.jmx
│   ├── mock-server/server.js         # Safe local staging mock on http://127.0.0.1:8089
│   ├── results/                      # JTL result logs
│   ├── reports/                      # Generated JMeter HTML dashboards
│   └── README.md
│
├── docs/                             # Complete QA & STQA submission documentation
│   ├── website-exploration.md        # Live UI exploration, selectors, and limitations
│   ├── test-plan.md                  # Master QA strategy, scope, entry/exit criteria
│   ├── test-cases.md                 # Detailed specification of all functional & load scenarios
│   ├── defect-report.md              # Verified bug reports (BUG-001 through BUG-007)
│   ├── traceability-matrix.csv       # Requirements Traceability Matrix (REQ-001..REQ-010)
│   ├── project-documentation.md      # Technical architecture & framework internals
│   └── project-completion-report.md  # Final project summary & checklist
│
├── reports/extent-reports/           # ExtentReport.html generated after Selenium runs
├── Jenkinsfile                       # 8-stage Declarative CI/CD pipeline
└── .gitignore
```

---

## Prerequisites

1. **Java JDK 17+** (`java -version`)
2. **Apache Maven 3.8+** (`mvn -version`)
3. **Node.js 18+ / 22+ & npm** (`node -v`, `npm -v`)
4. **Google Chrome** installed cleanly
5. **Apache JMeter 5.6+** *(required only to execute `.jmx` plans live)*
6. **Jenkins** *(optional, for running the declarative CI/CD pipeline)*

---

## Selenium Execution

Run the six TestNG scenarios using Maven from `selenium-framework/`:

```bash
cd selenium-framework
mvn clean test
```

Optional overrides:
- Headed browser execution: `mvn test -Dheadless=false`
- Run from repository root: `mvn -f selenium-framework/pom.xml test`

> **Note on Seeded Defect Exposure:** `TC04_CartQuantityAndTotalValidation` intentionally fails when run against `https://academybugs.com/` because AcademyBugs restricts cart quantity updates past `2` (`BUG-002`) and inflates Grand Total by `+$100.00` (`BUG-001`). Failure screenshots and exception details are automatically preserved.

---

## Cypress Execution

Install npm packages once, then execute `CYPRESS-TC01`:

```bash
cd cypress-framework
npm install
npm test
```

See [cypress-framework/README.md](cypress-framework/README.md) for interactive GUI mode (`npx cypress open`) and Electron flags.

---

## JMeter Execution

1. For Load (`JM-02`) and Stress (`JM-03`) scenarios, start the controlled local mock server first:
   ```bash
   node jmeter/mock-server/server.js
   ```
2. Run any plan in non-GUI mode from inside `jmeter/`:
   ```bash
   cd jmeter
   mkdir -p results reports

   # Baseline (2 threads -> public academybugs.com)
   jmeter -n -t scenarios/baseline-test.jmx -l results/baseline-results.jtl -e -o reports/baseline-report

   # Controlled Load (5 threads -> local mock 127.0.0.1:8089)
   jmeter -n -t scenarios/load-test.jmx -l results/load-results.jtl -e -o reports/load-report

   # Bounded Stress (25 threads -> local mock ONLY; never point at public website)
   jmeter -n -t scenarios/stress-test.jmx -l results/stress-results.jtl -e -o reports/stress-report
   ```

Detailed safety instructions and metric interpretations are in [jmeter/README.md](jmeter/README.md).

---

## Report & Artifact Locations

- **ExtentReports HTML:** [reports/extent-reports/ExtentReport.html](reports/extent-reports/ExtentReport.html)
- **Selenium Failure Screenshots:** `selenium-framework/screenshots/`
- **Selenium Execution Logs:** [selenium-framework/logs/automation.log](selenium-framework/logs/automation.log)
- **TestNG / Surefire Reports:** `selenium-framework/test-output/`
- **Cypress Failure Screenshots:** `cypress-framework/cypress/screenshots/`
- **JMeter JTL & HTML Dashboards:** `jmeter/results/` and `jmeter/reports/`

---

## Defect Documentation & RTM

- **Defect Report (7 Genuine Bugs):** [docs/defect-report.md](docs/defect-report.md)
- **Requirements Traceability Matrix:** [docs/traceability-matrix.csv](docs/traceability-matrix.csv)
- **Test Case Specifications:** [docs/test-cases.md](docs/test-cases.md)
- **Website Exploration Findings:** [docs/website-exploration.md](docs/website-exploration.md)

---

## Jenkins CI/CD Pipeline Setup

1. Ensure Jenkins has **Pipeline**, **JUnit**, and **HTML Publisher** *(optional)* plugins installed, plus **JDK 17+**, **Maven**, and **Node.js** configured on the Jenkins build agent.
2. Create a new **Pipeline** job in Jenkins pointing to this repository (`Pipeline script from SCM`) with script path `Jenkinsfile`.
3. Trigger **Build Now**. The 8 stages will verify tooling, execute Selenium & Cypress suites, preserve `UNSTABLE` state when seeded defects fail `TC04`, collect ExtentReports/logs/screenshots, and archive all test artifacts in `post { always }`.

---

## Known Limitations

- **Third-Party CDN Stall (`cdn.polyfill.io`):** Pages reference `https://cdn.polyfill.io/v2/polyfill.min.js`. Mitigated via `PageLoadStrategy.NONE` in Selenium (`DriverFactory`) and `blockHosts: ['cdn.polyfill.io']` in Cypress (`cypress.config.js`).
- **Checkout Gateway:** Guest billing details (`?ec_page=checkout_info`) are rendered (`CheckoutPage`), but final payment card processing cannot complete without sandbox gateway integration.
- **Local Tooling Availability:** Apache JMeter (`jmeter`) and Jenkins (`jenkins`) CLIs were not installed in the validation environment; therefore, `.jmx` plans were validated structurally alongside live verification of the Node mock server rather than live JMeter CLI execution against the host.
