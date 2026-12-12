// Custom Cypress commands for AcademyBugs E2E automation

Cypress.Commands.add('dismissOverlays', () => {
  cy.window().then((win) => {
    try {
      win.localStorage.setItem('tutorial-first-display', 'false');
    } catch (e) {
      // Ignore storage access warnings
    }
  });

  cy.get('body').then(($body) => {
    const tourClose = $body.find('.TourTip .pum-close:visible, #TourTip0 .popmake-close:visible, .TourTipClose:visible');
    if (tourClose.length > 0) {
      cy.wrap(tourClose.first()).click({ force: true });
    }

    const cookieAllow = $body.find('#cc-window a.cc-btn.cc-save.cc-allow:visible');
    if (cookieAllow.length > 0) {
      cy.wrap(cookieAllow.first()).click({ force: true });
    } else {
      const cookieDismiss = $body.find('#cc-window a.cc-btn.cc-dismiss:visible');
      if (cookieDismiss.length > 0) {
        cy.wrap(cookieDismiss.first()).click({ force: true });
      }
    }
  });
});
