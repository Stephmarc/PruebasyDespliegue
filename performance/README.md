# Plan de rendimiento (JMeter 5.6.3)

`bibliotech-plan.jmx`: 50 usuarios concurrentes (rampa de 10 s), 10 iteraciones cada uno.
Cada iteración: `GET /api/libros`, crea un estudiante y `POST /api/prestamos` sobre un libro de carga.
Aserciones: 200 en el GET y 201 en el préstamo (cualquier otro código cuenta como error).

```powershell
docker compose up -d --build
docker run --rm --network bibliotech-pc08_default -v "${PWD}/performance:/plan" alpine/jmeter:5.6.3 -n -t /plan/bibliotech-plan.jmx -Jhost=backend -Jport=8080 -Jusuarios=50 -Jiteraciones=10 -l /plan/resultados/resultados.jtl -e -o /plan/resultados/reporte
```

| Petición | Muestras | Error | Media | p95 | Máx. | Throughput |
|---|---|---|---|---|---|---|
| GET /api/libros | 500 | 0 % | 7,2 ms | 12 ms | 27 ms | 49,8/s |
| POST /api/prestamos | 500 | 0 % | 18,9 ms | 34 ms | 337 ms | 49,9/s |
| Total | 1501 | 0 % | 12,7 ms | 24,9 ms | 337 ms | 142,3/s |

**Hallazgo:** en la primera corrida (`resultados-antes/`) los 500 préstamos simultáneos sobre el mismo libro solo
descontaron 209 ejemplares (100000 → 99791): *actualización perdida* por lecturas concurrentes del stock.
**Corrección:** `LibroRepository.bloquearPorId` con `@Lock(PESSIMISTIC_WRITE)` (SELECT … FOR UPDATE) en
`registrarPrestamo()` y `devolverLibro()`, más la prueba `prestamosSimultaneos_noPierdenActualizaciones`.
Después de la corrección: 500 préstamos → 99500 ejemplares, exacto.
