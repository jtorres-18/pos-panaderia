# POS Panadería

Punto de venta (POS) para una panadería de barrio en Colombia. Corre en el PC de la caja, vende sin internet, imprime la tirilla y abre el cajón monedero de un kit POS (impresora térmica de 80 mm con cajón).

> **Estado:** primera versión usable: abrir caja, vender (efectivo o transferencia), imprimir la tirilla y cerrar caja con arqueo. Faltan los PIN por cajero, anular ventas y el inventario.

## Qué hace (fase 1)

- Vender con botones por categoría y cobrar en efectivo con cálculo de vueltas.
- Imprimir la tirilla y abrir el cajón (ESC/POS).
- Varios cajeros: cada uno entra con su PIN y cierra su turno con arqueo.
- Anular ventas (nunca se borran).

Más adelante: encargos con abono, inventario, recetas y reportes.

## Stack

| Capa | Tecnología |
|---|---|
| Backend | Java 21, Spring Boot 3, WebFlux, Project Reactor, R2DBC |
| Base de datos | PostgreSQL + Flyway |
| Frontend | Angular, servido por Nginx |
| Impresión | ESC/POS por red (TCP 9100), respaldo por USB |
| Contenedores | Docker y Docker Compose (Kubernetes con k3d solo para practicar) |
| CI/CD | GitHub Actions, GitHub Container Registry, SonarQube Cloud |
| Pruebas | JUnit 5, StepVerifier, ArchUnit, Testcontainers, Playwright |
| Gestión del trabajo | GitHub Projects (tablero, sprints y story points) |

Todo lo que se usa es gratis para un repositorio público. Ver [ADR 015](docs/adr/015-costo-cero.md).

## Arquitectura

Monolito modular con arquitectura hexagonal (puertos y adaptadores). Cada módulo (`catalogo`, `ventas`, `caja`, `usuarios`, `encargos`, `impresion`, `avisos`) tiene tres capas:

- `dominio/`: reglas del negocio en Java puro, sin Spring.
- `aplicacion/`: casos de uso y puertos (interfaces).
- `infraestructura/`: adaptadores (WebFlux, R2DBC, impresora).

Las dependencias solo apuntan hacia adentro, y ArchUnit lo verifica en cada build. Las decisiones están en [`docs/adr/`](docs/adr/).

## Estructura

```
backend/         API en Spring Boot (Maven)
frontend/        Angular
deploy/qa/       ambiente de QA (Compose aparte en el PC de desarrollo)
deploy/pos/      producción en el PC de la panadería
deploy/k8s/      manifiestos para practicar con k3d
docs/adr/        registros de decisiones de arquitectura
docker-compose.yml  PostgreSQL para desarrollo
```

## Arrancar en desarrollo

Requisitos: Docker Desktop. Para trabajar el código también Java 21, Maven y Node LTS.

**Probar todo el POS** (el que se parece a producción, con la impresora virtual):

```bash
cp .env.example .env                       # y cambia la contraseña
docker compose --profile app up --build    # abre http://localhost:8088
docker compose logs -f backend             # aquí aparece cada tirilla como texto
```

**Desarrollar** (backend y frontend desde el IDE, solo la base de datos en Docker):

```bash
docker compose up -d                       # PostgreSQL en localhost:5432
cd backend && mvn spring-boot:run          # API en localhost:8080 (necesita las variables del .env)
cd frontend && npm ci && npm start         # pantalla en localhost:4200
```

Pruebas: `cd backend && mvn verify` (las de integración necesitan Docker) y `cd frontend && npm run test:ci`.

**Imprimir de verdad:** en el `.env` pon `IMPRESORA_MODO=red` y la IP de la impresora en `IMPRESORA_HOST`. Si no sale bien la ñ o las tildes, hay que confirmar la tabla de caracteres con la hoja de prueba de la impresora.

## Ambientes

| Ambiente | Dónde | Datos |
|---|---|---|
| Desarrollo | PC del desarrollador | Inventados |
| QA | PC del desarrollador, proyecto Compose `pos-qa` en otros puertos | Inventados |
| Producción | PC de la panadería | Reales (nunca salen de ahí) |

La misma imagen que pasa QA es la que llega a producción, con aprobación manual. Ver [ADR 013](docs/adr/013-ambientes-qa-y-produccion.md).

## Cómo contribuir

Lee [CONTRIBUTING.md](CONTRIBUTING.md). Resumen: una historia = un issue = una rama = un PR.

## Licencia

[MIT](LICENSE)
