package co.panaderia.pos.catalogo.aplicacion;

import co.panaderia.pos.catalogo.dominio.Producto;
import reactor.core.publisher.Flux;

public class ListarProductos {

    private final ProductoRepositorio productos;

    public ListarProductos(ProductoRepositorio productos) {
        this.productos = productos;
    }

    public Flux<Producto> ejecutar() {
        return productos.listarActivos();
    }
}
