import './commands';

// Ignore third-party WordPress/plugin script errors unrelated to test assertions
Cypress.on('uncaught:exception', () => {
  return false;
});
