/// <reference types="cypress" />

describe('CYPRESS-TC01 - AcademyBugs E-Commerce Add-to-Cart Workflow', () => {
  it('should navigate from homepage to catalog, verify product details, add item to cart, and validate cart contents', () => {
    cy.fixture('products').then((data) => {
      const product = data.defaultProduct;

      // 1-2. Open AcademyBugs homepage (suppress first-visit tutorial modal before load)
      cy.visit('/', {
        onBeforeLoad(win) {
          win.localStorage.setItem('tutorial-first-display', 'false');
        }
      });
      cy.title().should('include', 'AcademyBugs');
      cy.get('#menu-primary-menu').should('be.visible');
      cy.dismissOverlays();

      // 3. Navigate to Find Bugs product listing and open target product
      cy.get('#menu-item-561 a').click();
      cy.url().should('include', '/find-bugs');
      cy.get('ul#ec_store_product_list > li.ec_product_li').should('have.length', 18);

      cy.contains('ul#ec_store_product_list h3.ec_product_title_type1 > a', product.name)
        .click();

      // 4. Verify product details (desktop column .ec_details_right)
      cy.url().should('include', `/store/${product.slug}`);
      cy.dismissOverlays();
      cy.get('.ec_details_right h1.ec_details_title')
        .should('be.visible')
        .and('contain.text', product.name);
      cy.get('.ec_details_right .ec_details_price span.ec_product_price')
        .should('be.visible')
        .and('contain.text', product.price);
      cy.get('.ec_details_main_image img')
        .should('be.visible')
        .and(($img) => {
          expect($img[0].naturalWidth).to.be.greaterThan(0);
        });

      // 5-6. Add product to cart and verify navigation to /my-cart/
      cy.get('.ec_details_right .ec_details_add_to_cart input[type="submit"]').click();
      cy.url().should('include', '/my-cart');

      // 7. Validate shopping cart contents and checkout progression link
      cy.get('tr.ec_cartitem_row', { timeout: 15000 }).should('have.length', 1);
      cy.get('tr.ec_cartitem_row a.ec_cartitem_title').should('contain.text', product.name);
      cy.get('tr.ec_cartitem_row td.ec_cartitem_price').should('contain.text', product.price);
      cy.get('tr.ec_cartitem_row input.ec_quantity').should('have.value', '1');
      cy.get('#ec_cart_subtotal').should('contain.text', product.price);
      cy.get('a.ec_cart_button_checkout')
        .should('be.visible')
        .and('have.attr', 'href')
        .and('include', 'ec_page=checkout_info');
    });
  });
});
