// Flujos E2E de BiblioTech contra la aplicación real (frontend :4200 + backend :8080).
const sufijo = Date.now().toString().slice(-6);

describe('BiblioTech E2E', () => {
  it('Flujo 1: registrar un libro y verlo en la lista', () => {
    cy.visit('/libros');
    cy.get('[data-cy=isbn]').type(`978-E2E-${sufijo}`);
    cy.get('[data-cy=titulo]').type(`Pruebas E2E ${sufijo}`);
    cy.get('[data-cy=autor]').type('Equipo QA');
    cy.get('[data-cy=ejemplares]').clear().type('2');
    cy.get('[data-cy=btn-registrar-libro]').click();

    cy.get('[data-cy=mensaje-libro]').should('contain', 'registrado');
    cy.contains('[data-cy=fila-libro]', `Pruebas E2E ${sufijo}`).should('contain', 'DISPONIBLE');
    cy.screenshot('flujo1-libro-registrado');
  });

  it('Flujo 1-b: el formulario rechaza ISBN vacío y ejemplares negativos', () => {
    cy.visit('/libros');
    cy.get('[data-cy=ejemplares]').clear().type('-1');
    cy.get('[data-cy=btn-registrar-libro]').click();
    cy.get('[data-cy=error-isbn]').should('be.visible');
    cy.get('[data-cy=error-ejemplares]').should('be.visible');
    cy.screenshot('flujo1b-validaciones');
  });

  it('Flujo 2: registrar un estudiante', () => {
    cy.visit('/prestamos');
    cy.get('[data-cy=dni]').type(`71${sufijo}`);
    cy.get('[data-cy=nombre]').type(`Estudiante E2E ${sufijo}`);
    cy.get('[data-cy=btn-registrar-estudiante]').click();

    cy.get('[data-cy=mensaje-prestamo]').should('contain', 'registrado con ID').and('contain', 'ACTIVO');
    cy.get('[data-cy=select-estudiante]').should('contain', `Estudiante E2E ${sufijo}`);
    cy.screenshot('flujo2-estudiante-registrado');
  });

  it('Flujo 3: prestar un libro y ver bajar sus ejemplares', () => {
    const isbn = `978-F3-${sufijo}`;
    cy.request('POST', `${Cypress.env('api')}/libros`,
      { isbn, titulo: `Libro F3 ${sufijo}`, autor: 'QA', ejemplaresDisponibles: 3 }).its('body.id').then((libroId) => {
      cy.request('POST', `${Cypress.env('api')}/estudiantes`,
        { dni: `72${sufijo}`, nombre: `Lector F3 ${sufijo}` }).its('body.id').then((estudianteId) => {
        cy.visit('/prestamos');
        cy.get('[data-cy=select-libro]').should('contain', `Libro F3 ${sufijo} (3 disp.)`);
        cy.get('[data-cy=select-estudiante]').select(String(estudianteId));
        cy.get('[data-cy=select-libro]').select(String(libroId));
        cy.get('[data-cy=btn-registrar-prestamo]').click();

        cy.get('[data-cy=mensaje-prestamo]').should('contain', 'registrado');
        cy.get('[data-cy=select-libro]').should('contain', `Libro F3 ${sufijo} (2 disp.)`);
        cy.screenshot('flujo3-prestamo-baja-ejemplar');

        cy.visit('/libros');
        cy.contains('[data-cy=fila-libro]', isbn).find('[data-cy=ejemplares-libro]').should('have.text', '2');
      });
    });
  });

  it('Flujo 3-b: devolver el préstamo restituye el ejemplar', () => {
    cy.visit('/prestamos');
    cy.contains('[data-cy=fila-prestamo]', `Libro F3 ${sufijo}`).find('[data-cy=btn-devolver]').click();
    cy.get('[data-cy=mensaje-prestamo]').should('contain', 'devuelto');
    cy.get('[data-cy=select-libro]').should('contain', `Libro F3 ${sufijo} (3 disp.)`);
    cy.screenshot('flujo3b-devolucion');
  });
});
