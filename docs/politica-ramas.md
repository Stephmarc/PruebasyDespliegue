# Política de ramas y revisión (Git Flow)

| Rama | Uso | Reglas |
|---|---|---|
| `main` | Producción. Cada merge despliega (cd.yml) | Protegida: solo por pull request desde `develop`, CI en verde obligatorio, sin push directo ni force-push |
| `develop` | Integración de funcionalidades terminadas | Solo por pull request desde `feature/*`, CI en verde obligatorio |
| `feature/<tema>` | Trabajo aislado de una funcionalidad | Nace de `develop` y vuelve a `develop` por PR |

## Criterios para aprobar un PR
1. El workflow **BiblioTech CI** está en verde (backend, frontend, SonarCloud y seguridad).
2. El quality gate de SonarCloud aprobado y sin secretos expuestos (Trivy).
3. La descripción explica qué cambia, por qué y cómo se probó.
4. No se suben `.env`, contraseñas ni tokens: solo `.env.example` y GitHub Secrets.
5. El revisor deja comentarios concretos (archivo y línea) y el autor los atiende antes del merge.

Commits con prefijo: `feat`, `fix`, `ci`, `cd`, `docs`, `perf`, `chore`.
