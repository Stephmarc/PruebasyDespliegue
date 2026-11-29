# Estrategia de entrega: blue-green (con Render)

**Elegida: blue-green.** BiblioTech tiene un solo nodo por servicio en el plan gratuito, así que rolling
(reemplazar instancias de a poco) no aplica, y canary necesita dividir tráfico entre versiones, lo que el
plan gratuito no ofrece. Render hace un despliegue *zero-downtime* que en la práctica es blue-green: levanta
la versión nueva (green) junto a la actual (blue), espera a que el health check `/api/libros` responda y recién
entonces cambia el tráfico. Si la nueva versión no pasa el health check, el tráfico sigue en la anterior.

**Rollback** (las imágenes son inmutables y versionadas en GHCR, por ejemplo `1.0.0`, `1.0.1`, `sha-xxxx`):
1. Automático: si el health check falla, Render no cambia el tráfico.
2. Manual rápido: en Render > Deploys > *Rollback* sobre el despliegue anterior.
3. Por pipeline: ejecutar `cd.yml` (workflow_dispatch) con la versión anterior o revertir el merge en `main`
   (`git revert`), lo que vuelve a publicar y desplegar la versión estable.
