# ADR 001: El POS es local primero

- **Estado:** Aceptada
- **Fecha:** 2026-12-08

## Contexto

La panadería está en un municipio donde el internet puede caerse. Si la caja depende de un servidor en internet, una caída detiene las ventas.

## Decisión

El POS corre completo en el PC de la caja: backend, base de datos y frontend. Vende, imprime y cuadra caja sin internet. Lo que sale del PC son copias (respaldos) y avisos.

## Alternativas descartadas

- Sistema 100 % en la nube: una caída de internet detendría las ventas.

## Consecuencias

- La venta nunca espera a la red.
- El PC de la caja es un punto único de falla; se mitiga con respaldos y con la recuperación de la ADR 012.
