# ADR 006: Impresión ESC/POS propia por red

- **Estado:** Aceptada
- **Fecha:** 2026-12-08

## Contexto

La tirilla y la apertura del cajón usan una impresora térmica de 80 mm con comandos ESC/POS. El cajón se abre con un pulso que manda la impresora.

## Decisión

Un adaptador propio que manda ESC/POS por TCP al puerto 9100 de la impresora, con Reactor Netty. Si la impresora no tiene puerto de red, se usa un adaptador por USB con `javax.print`, aislado del hilo reactivo. Para pruebas y QA hay una impresora virtual.

## Alternativas descartadas

- Solo USB: bloquea el hilo reactivo y es difícil pasar un USB a un contenedor.
- Librerías de terceros en el núcleo.

## Consecuencias

- Hay que confirmar la tabla de caracteres de la impresora para que salgan bien las tildes y la ñ.
- La impresora necesita IP fija en la red local.
