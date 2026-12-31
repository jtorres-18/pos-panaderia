package co.panaderia.pos.caja.aplicacion;

import reactor.core.publisher.Mono;

/** Puerto de salida: imprimir el resumen del cierre. Lo implementa el módulo de impresión. */
public interface ImpresionDeCierre {

    Mono<Void> imprimir(ResumenDeCierre resumen);
}
