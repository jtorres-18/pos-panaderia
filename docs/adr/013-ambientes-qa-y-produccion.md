# ADR 013: Dos ambientes: QA y producción

- **Estado:** Aceptada
- **Fecha:** 2026-12-08

## Contexto

Los cambios deben probarse antes de llegar a la caja, sin quitarle recursos al PC de la panadería ni pagar servidores.

## Decisión

QA corre en el PC de desarrollo como proyecto Compose aparte (`pos-qa`), en otros puertos, con su propio volumen y datos inventados, impresora virtual y el aviso "AMBIENTE QA". Las imágenes se construyen una vez, etiquetadas con el SHA del commit en GitHub Container Registry. La misma imagen probada en QA se promueve a producción con una etiqueta `vX.Y.Z` y aprobación manual en el Environment `production`.

## Alternativas descartadas

- QA en el PC de la panadería: las pruebas le quitan recursos a la caja.
- QA en una EC2 de AWS: cuesta cada mes.
- Reconstruir las imágenes para producción: lo que llega no sería lo que se probó.

## Consecuencias

- Nunca se copian datos reales a QA sin anonimizarlos.
