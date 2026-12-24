# ADR 004: PostgreSQL con Flyway

- **Estado:** Aceptada
- **Fecha:** 2026-12-08

## Contexto

Se necesita una base de datos que sirva en el PC de la panadería y, más adelante, en la nube.

## Decisión

PostgreSQL en un contenedor, con el esquema versionado por migraciones de Flyway en `backend/src/main/resources/db/migration`.

## Alternativas descartadas

- MySQL: conocido, pero la meta de aprendizaje es PostgreSQL.
- H2: no sirve para producción.

## Consecuencias

- Cada cambio de esquema es una migración nueva; nunca se edita una ya aplicada.
- Las pruebas de integración usan Testcontainers con el mismo PostgreSQL.
