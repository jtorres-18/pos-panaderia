# ADR 009: Terraform para la infraestructura de AWS

- **Estado:** Aceptada, pospuesta (ADR 015)
- **Fecha:** 2026-12-08

## Contexto

Cuando llegue la nube, la infraestructura debe poder crearse, repetirse y destruirse con seguridad.

## Decisión

Toda la infraestructura de AWS se define con Terraform. Mientras tanto se puede practicar con el proveedor de GitHub (repositorio, reglas, etiquetas).

## Alternativas descartadas

- Crear recursos a mano en la consola: no se puede repetir ni destruir con seguridad.

## Consecuencias

- El estado de Terraform nunca se sube al repo público.
