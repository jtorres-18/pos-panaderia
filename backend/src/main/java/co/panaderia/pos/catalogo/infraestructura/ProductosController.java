package co.panaderia.pos.catalogo.infraestructura;

import co.panaderia.pos.catalogo.aplicacion.CrearProducto;
import co.panaderia.pos.catalogo.aplicacion.ListarProductos;
import co.panaderia.pos.catalogo.dominio.Producto;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/productos")
class ProductosController {

    private final ListarProductos listarProductos;
    private final CrearProducto crearProducto;

    ProductosController(ListarProductos listarProductos, CrearProducto crearProducto) {
        this.listarProductos = listarProductos;
        this.crearProducto = crearProducto;
    }

    record ProductoPeticion(String nombre, long precio, String categoria) {
    }

    record ProductoRespuesta(UUID id, String nombre, long precio, String categoria) {
        static ProductoRespuesta de(Producto producto) {
            return new ProductoRespuesta(producto.id(), producto.nombre(), producto.precio(), producto.categoria());
        }
    }

    @GetMapping
    Flux<ProductoRespuesta> listar() {
        return listarProductos.ejecutar().map(ProductoRespuesta::de);
    }

    @PostMapping
    Mono<ProductoRespuesta> crear(@RequestBody ProductoPeticion peticion) {
        return crearProducto.ejecutar(peticion.nombre(), peticion.precio(), peticion.categoria())
                .map(ProductoRespuesta::de);
    }
}
