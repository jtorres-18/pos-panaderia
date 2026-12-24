# ADR 007: Sincronización con patrón outbox

- **Estado:** Aceptada; el envío a la nube está pospuesto (ADR 015)
- **Fecha:** 2026-12-08

## Contexto

En el futuro, algunos datos (ventas, cierres) podrían enviarse a la nube para reportes, sin depender del internet para vender.

## Decisión

Cada venta guarda en la misma transacción un evento en una tabla `outbox`. Un proceso aparte lo envía cuando hay internet. Por ahora la tabla se llena pero nadie la consume.

## Alternativas descartadas

- Llamar a la nube dentro de la venta: falla si no hay internet.

## Consecuencias

- La puerta a la nube queda abierta sin costo.
- Hay que limpiar la tabla cuando exista el consumidor.
