package co.panaderia.pos.catalogo.aplicacion;

import co.panaderia.pos.catalogo.dominio.Producto;
import reactor.core.publisher.Mono;

public class CrearProducto {

    private final ProductoRepositorio productos;

    public CrearProducto(ProductoRepositorio productos) {
        this.productos = productos;
    }

    public Mono<Producto> ejecutar(String nombre, long precio, String categoria) {
        return Mono.fromSupplier(() -> Producto.nuevo(nombre, precio, categoria))
                .flatMap(productos::guardar);
    }
}
