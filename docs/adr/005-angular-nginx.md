# ADR 005: Angular en su propio contenedor con Nginx

- **Estado:** Aceptada
- **Fecha:** 2026-12-08

## Contexto

La pantalla de la caja es una aplicación web que se abre en el navegador del PC.

## Decisión

Angular compilado y servido por Nginx en su propio contenedor. Nginx también enruta `/api` al backend, así frontend y backend comparten origen y no hace falta CORS.

## Alternativas descartadas

- Angular dentro del .jar del backend: con contenedores ya no ahorra nada y amarra frontend y backend a la misma versión.

## Consecuencias

- Frontend y backend se construyen y versionan por separado.
