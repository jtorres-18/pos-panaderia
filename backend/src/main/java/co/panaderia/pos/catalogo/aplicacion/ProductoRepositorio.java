package co.panaderia.pos.catalogo.aplicacion;

import co.panaderia.pos.catalogo.dominio.Producto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Puerto de salida: dónde se guardan los productos. */
public interface ProductoRepositorio {

    Mono<Producto> guardar(Producto producto);

    /** Solo los activos, ordenados por categoría y nombre. */
    Flux<Producto> listarActivos();

    Mono<Long> contar();
}
