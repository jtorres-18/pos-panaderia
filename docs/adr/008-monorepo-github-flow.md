# ADR 008: Monorepo en GitHub, GitHub Flow y Conventional Commits

- **Estado:** Aceptada
- **Fecha:** 2026-12-08

## Contexto

El proyecto lo trabajan dos personas y el dueño del repo es el único que aprueba.

## Decisión

Un solo repositorio público en GitHub con backend, frontend, despliegue y documentación. GitHub Flow: `main` siempre desplegable y una rama corta por historia, fusionada por PR. Mensajes con Conventional Commits. El trabajo se organiza en GitHub Projects.

## Alternativas descartadas

- Git Flow: demasiadas ramas para un equipo de dos.
- Un repositorio por componente: más coordinación sin beneficio.

## Consecuencias

- `main` protegida: CI en verde obligatorio y aprobación del dueño (CODEOWNERS).
