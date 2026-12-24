# ADR 010: Las ventas se anulan, nunca se borran

- **Estado:** Aceptada
- **Fecha:** 2026-12-08

## Contexto

El cuadre de caja y la auditoría necesitan saber todo lo que pasó, incluso lo que se corrigió.

## Decisión

Una venta equivocada se anula: queda guardada con estado ANULADA, quién la anuló, cuándo y por qué. No existe borrado físico de ventas.

## Alternativas descartadas

- Borrado físico: rompe el cuadre de caja y la auditoría.

## Consecuencias

- Los reportes y el cuadre excluyen las ventas anuladas, pero las muestran aparte.
