package co.panaderia.pos.ventas.aplicacion;

import co.panaderia.pos.ventas.dominio.Venta;
import reactor.core.publisher.Mono;

/** Puerto de salida: guarda la venta con sus líneas y devuelve la venta con su número consecutivo. */
public interface VentaRepositorio {

    Mono<Venta> guardar(Venta venta);
}
