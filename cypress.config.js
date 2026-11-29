const { defineConfig } = require('cypress');

// E2E de BiblioTech. Ejecutar desde la raíz con la app levantada: npx cypress run
module.exports = defineConfig({
  e2e: {
    baseUrl: 'http://localhost:4200',
    specPattern: 'e2e/**/*.cy.js',
    supportFile: false,
    video: false,
    screenshotsFolder: 'e2e/screenshots',
    env: { api: 'http://localhost:8080/api' },
  },
});
