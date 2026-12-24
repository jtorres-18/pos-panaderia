# ADR 014: Varios cajeros con usuario y PIN

- **Estado:** Aceptada
- **Fecha:** 2026-12-08

## Contexto

La caja no la maneja siempre la misma persona, y hay que saber quién vendió y quién responde por un faltante.

## Decisión

Cada persona tiene usuario y PIN de 4 a 6 dígitos, guardado con hash BCrypt. Roles CAJERO y ADMINISTRADOR. Cada turno se abre y se cierra con su propio arqueo. Cada venta y anulación guarda el cajero y el turno. La tirilla imprime "Atendió: nombre". Hay botón "Cambiar cajero" y bloqueo por inactividad. Los casos de uso reciben el cajero por un puerto `CajeroActual`.

## Alternativas descartadas

- Un solo usuario compartido: no se sabe quién vendió ni quién responde por un faltante.
- Usuario y contraseña larga: lento para cambiar de persona en plena venta.

## Consecuencias

- Un PIN corto es débil: se limita el número de intentos.
