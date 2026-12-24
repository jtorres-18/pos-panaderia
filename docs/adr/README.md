# Registros de decisiones de arquitectura (ADR)

Cada ADR explica una decisión, por qué se tomó y qué se descartó. Una ADR no se edita para cambiar la decisión: se escribe una nueva que la reemplaza y se marca la vieja como *Reemplazada por ADR NNN*.

Para una nueva, copia [`000-plantilla.md`](000-plantilla.md).

| ADR | Decisión | Estado |
|---|---|---|
| [001](001-local-primero.md) | El POS es local primero | Aceptada |
| [002](002-monolito-modular-hexagonal.md) | Monolito modular con arquitectura hexagonal | Aceptada |
| [003](003-java-spring-reactivo.md) | Java 21 y Spring Boot 3 reactivo | Aceptada |
| [004](004-postgresql-flyway.md) | PostgreSQL con Flyway | Aceptada |
| [005](005-angular-nginx.md) | Angular en su propio contenedor con Nginx | Aceptada |
| [006](006-impresion-escpos.md) | Impresión ESC/POS propia por red | Aceptada |
| [007](007-outbox.md) | Sincronización con patrón outbox | Aceptada; el envío a la nube está pospuesto (ADR 015) |
| [008](008-monorepo-github-flow.md) | Monorepo en GitHub, GitHub Flow y Conventional Commits | Aceptada |
| [009](009-terraform.md) | Terraform para la infraestructura de AWS | Aceptada, pospuesta (ADR 015) |
| [010](010-anular-no-borrar.md) | Las ventas se anulan, nunca se borran | Aceptada |
| [011](011-compose-en-produccion.md) | Docker Compose en la panadería; Kubernetes solo para practicar | Aceptada |
| [012](012-recuperacion.md) | Recuperación en otro PC en menos de una hora | Aceptada |
| [013](013-ambientes-qa-y-produccion.md) | Dos ambientes: QA y producción | Aceptada |
| [014](014-varios-cajeros.md) | Varios cajeros con usuario y PIN | Aceptada |
| [015](015-costo-cero.md) | Costo cero por ahora | Aceptada |
