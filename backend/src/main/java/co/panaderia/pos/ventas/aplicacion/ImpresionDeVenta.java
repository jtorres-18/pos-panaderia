package co.panaderia.pos.ventas.aplicacion;

import co.panaderia.pos.ventas.dominio.Venta;
import reactor.core.publisher.Mono;

/** Puerto de salida: imprimir la tirilla. Lo implementa el módulo de impresión. */
public interface ImpresionDeVenta {

    Mono<Void> imprimir(Venta venta, boolean abrirCajon);
}
