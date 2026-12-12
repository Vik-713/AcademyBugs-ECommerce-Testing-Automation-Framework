# AcademyBugs Cypress Test Automation Framework

This module implements **CYPRESS-TC01**, the automated end-to-end shopping cart workflow test for [AcademyBugs.com](https://academybugs.com/) using Cypress and JavaScript.

## Scenario Implemented

- **ID:** `CYPRESS-TC01`
- **File:** `cypress/e2e/cart.cy.js`
- **Workflow Covered:**
  1. Opens AcademyBugs homepage (`/`) and verifies primary navigation.
  2. Navigates to the **Find Bugs** catalog (`/find-bugs/`) and verifies all 18 products render.
  3. Selects **DNK Yellow Shoes** (`/store/dnk-yellow-shoes/`) and validates product name, price (`$45.00`), and loaded product image.
  4. Clicks **ADD TO CART**, waits for redirect to `/my-cart/`, and validates cart row details, subtotal, and checkout link.

## Prerequisites

- Node.js (v20+, tested on `v26.0.0`)
- npm
- Google Chrome (or bundled Electron with Cypress `16.5.1`)

## Installation & Execution

Run the following commands from `cypress-framework/`:

```bash
cd cypress-framework
npm install
npm test
```

> **Note:** `npm test` invokes `scripts/run-cypress.js`, which clears `ELECTRON_RUN_AS_NODE` (if inherited from Electron-based IDEs) and runs Cypress in headless Chrome cleanly. `cypress.config.js` also sets `blockHosts: ['cdn.polyfill.io']` to prevent stalls from that unreachable external script.

### Additional Commands

- Headed interactive runner:
  ```bash
  npx cypress open
  ```
- Run specifically in headless Chrome:
  ```bash
  npm run cy:run
  ```

## Failure Screenshots

Failure screenshots are automatically captured by Cypress (`screenshotOnRunFailure: true`) under:
- `cypress-framework/cypress/screenshots/`
