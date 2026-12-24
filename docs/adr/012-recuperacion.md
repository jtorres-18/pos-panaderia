# ADR 012: Recuperación en otro PC en menos de una hora

- **Estado:** Aceptada
- **Fecha:** 2026-12-08

## Contexto

Si el PC de la caja se daña, la panadería no puede quedarse días sin vender.

## Decisión

Respaldo con `pg_dump` al hacer el cierre del día (el PC se apaga al cerrar), copiado a un disco USB y, cifrado, a Google Drive. Para recuperar: instalar Docker en otro PC, bajar la última versión publicada, restaurar el último respaldo y conectar la impresora. Meta: menos de una hora. El procedimiento se ensaya.

## Alternativas descartadas

- Dos equipos en paralelo con alta disponibilidad: demasiado costo y complejidad para una sola caja.

## Consecuencias

- Se pueden perder las ventas del día desde el último respaldo; se revisa si conviene respaldar más seguido.
- Si falta el respaldo del día anterior o quedó una copia sin subir a Drive, se hace al prender el PC.
