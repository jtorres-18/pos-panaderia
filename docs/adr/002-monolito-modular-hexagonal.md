# ADR 002: Monolito modular con arquitectura hexagonal

- **Estado:** Aceptada
- **Fecha:** 2026-12-08

## Contexto

El sistema es pequeño y corre en un solo PC, pero va a crecer (encargos, inventario, recetas, reportes) y es un proyecto para aprender arquitectura limpia.

## Decisión

Un solo despliegue (monolito) dividido en módulos: `catalogo`, `ventas`, `caja`, `usuarios`, `encargos`, `impresion`, `avisos` y `compartido`. Cada módulo tiene `dominio` (Java puro), `aplicacion` (casos de uso y puertos) e `infraestructura` (adaptadores). Las dependencias solo apuntan hacia adentro y ArchUnit lo verifica en cada build.

## Alternativas descartadas

- Microservicios: demasiada infraestructura para un PC.
- MVC en capas controller-service-repository: al crecer, la lógica del negocio queda amarrada a Spring, a JPA y a la base de datos.

## Consecuencias

- El dominio se prueba sin Spring ni base de datos.
- Hay más clases (puertos, adaptadores, mappers) que en un MVC.
