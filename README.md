# BiblioTech V2 — PC08

## Estrategia de ramas

- `main`: versión estable publicada.
- `develop`: integración de funcionalidades terminadas.
- `feature/*`: trabajo aislado que se integra a `develop` mediante pull request.

La práctica original de validación de estudiantes suspendidos se conserva en el historial anterior de `develop` y en sus ramas de trabajo. La arquitectura full stack se incorporó mediante `feature/alineacion-bibliotech-v2`.

## Configuración local

1. Copia `.env.example` como `.env`.
2. Cambia la contraseña de ejemplo por una contraseña local segura.
3. Construye e inicia toda la aplicación:

   ```bash
   docker compose up -d --build
   ```

4. Abre el frontend en `http://localhost:4200`.
5. La API queda disponible en `http://localhost:8080/api/prestamos`.

Para detener los contenedores ejecuta `docker compose down`. Los datos de PostgreSQL se conservan en el volumen `postgres_data`; usa `docker compose down -v` únicamente si deseas reiniciar también los datos.

## Documentación y verificaciones

- Informe entregable: `docs/seguridad/Informe_Seguridad_BiblioTech.pdf`.
- Versión editable: `docs/seguridad/Informe_Seguridad_BiblioTech.docx`.
- Fuente del informe: `docs/seguridad/informe-seguridad.md`.
- Estrategia de pruebas: `docs/estrategias-pruebas.md`.
- CI: Maven/JUnit para el backend y ESLint/build para el frontend.

Los secretos no deben escribirse en archivos rastreados por Git.

## Estrategia de pruebas (Producto U1)

Requisitos: Java 21, Maven 3.9+, Node.js 24.15 o superior (Angular 22 no arranca con versiones menores).

| Comando | Qué comprueba |
|---|---|
| `cd backend && mvn test` | 37 pruebas: unitarias (JUnit 5, AAA), camino básico y Mockito |
| `cd backend && mvn verify` | + 20 pruebas `@WebMvcTest`/`@SpringBootTest` (H2) y reporte JaCoCo ≥ 80 % en `target/site/jacoco` |
| `cd frontend && npm install && npx ng test --watch=false --coverage` | 15 pruebas Angular (en Angular 22 el flag es `--coverage`) |
| `cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=h2` | API en :8080 con datos demo, sin PostgreSQL |
| `cd frontend && npx ng serve` | Pantallas `/libros` y `/prestamos` en :4200 |
| `npm install && npx cypress run` | 3 flujos E2E (5 pruebas) con la app levantada, desde la raíz |
| `npx newman run postman/coleccion.json` | 17 requests / 34 asserts de la API |

Informe: `docs/Informe_Estrategia_Pruebas_BiblioTech.docx` · capturas y grafos en `docs/capturas/` · casos de RN-01 en `docs/casos-prueba-RN01.xlsx`.
