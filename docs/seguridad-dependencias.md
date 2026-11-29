# Escaneo de dependencias del backend (Trivy)

Herramienta: Trivy 0.69.3 sobre el jar empaquetado (`bibliotech_v2-0.0.1-SNAPSHOT.jar`), severidades MEDIUM, HIGH y CRITICAL.
También corre en cada push en el job **Seguridad** de `ci.yml` (falla si hay HIGH/CRITICAL con parche o secretos expuestos).

| # | Dependencia | Versión | CVE | Severidad | Riesgo | Acción |
|---|---|---|---|---|---|---|
| 1 | tomcat-embed-core | 11.0.24 | CVE-2026-65182 | CRITICAL | Bypass de restricciones de seguridad | Subir a 11.0.25 (`tomcat.version`) |
| 2 | tomcat-embed-core | 11.0.24 | CVE-2026-65637 | CRITICAL | Bypass HTTP/2 sin authority | Subir a 11.0.25 |
| 3 | tomcat-embed-core | 11.0.24 | CVE-2026-65905 | CRITICAL | Bypass de autenticación DIGEST | Subir a 11.0.25 |
| 4 | tomcat-embed-core | 11.0.24 | CVE-2026-68525 | CRITICAL | Acceso no autorizado vía FORM | Subir a 11.0.25 |
| 5 | jackson-core | 3.1.5 | CVE-2026-89407 | HIGH | DoS por backtracking de regex | Subir Jackson a 3.1.7 (`jackson-bom.version`) |
| 6 | jackson-core | 3.1.5 | CVE-2026-89425 | HIGH | DoS por crecimiento de StringBuilder | Subir a 3.1.7 |
| 7 | jackson-databind | 3.1.5 | CVE-2026-68497 | HIGH | DoS por parseo numérico sin límite | Subir a 3.1.7 |
| 8 | jackson-databind | 3.1.5 | CVE-2026-91776 | HIGH | DoS por caché sin límite | Subir a 3.1.7 |
| 9 | jackson-databind | 3.1.5 | CVE-2026-91777 | HIGH | DoS por referencias adelantadas | Subir a 3.1.7 |
| 10-11 | jackson-databind | 3.1.5 | CVE-2026-19032 y otra MEDIUM | MEDIUM | Resolución de URI en Path | Subir a 3.1.7 |

**Resultado:** antes 11 vulnerabilidades (4 CRITICAL, 5 HIGH, 2 MEDIUM) → después **0**
(`docs/evidencias-u2/trivy-antes.txt` y `trivy-despues.txt`). Las 58 pruebas siguen en verde con las versiones nuevas.
Prevención: el job de Trivy en el CI bloquea el merge si aparece una vulnerabilidad HIGH/CRITICAL con parche.
