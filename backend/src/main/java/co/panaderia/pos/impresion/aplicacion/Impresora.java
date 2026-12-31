package co.panaderia.pos.impresion.aplicacion;

import reactor.core.publisher.Mono;

/** Puerto de salida: la impresora. Hay una por red (TCP 9100) y una virtual para desarrollo y QA. */
public interface Impresora {

    Mono<Void> enviar(Impresion impresion);
}
