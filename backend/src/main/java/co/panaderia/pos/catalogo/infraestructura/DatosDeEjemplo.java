package co.panaderia.pos.catalogo.infraestructura;

import co.panaderia.pos.catalogo.aplicacion.ProductoRepositorio;
import co.panaderia.pos.catalogo.dominio.Producto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

/**
 * Productos INVENTADOS para desarrollo y QA (perfil "demo"). Los precios reales de la panadería
 * no van en el repositorio: se cargan desde la pantalla de la caja.
 */
@Component
@Profile("demo")
class DatosDeEjemplo implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosDeEjemplo.class);

    private final ProductoRepositorio productos;

    DatosDeEjemplo(ProductoRepositorio productos) {
        this.productos = productos;
    }

    @Override
    public void run(ApplicationArguments args) {
        productos.contar()
                .filter(cantidad -> cantidad == 0)
                .flatMapMany(cantidad -> Flux.just(
                        Producto.nuevo("Pan de ejemplo", 500, "Panes"),
                        Producto.nuevo("Pan grande de ejemplo", 1500, "Panes"),
                        Producto.nuevo("Pastel de ejemplo", 3000, "Pasteles"),
                        Producto.nuevo("Torta porción de ejemplo", 4500, "Tortas"),
                        Producto.nuevo("Café de ejemplo", 2000, "Bebidas"),
                        Producto.nuevo("Gaseosa de ejemplo", 3500, "Bebidas")))
                .concatMap(productos::guardar)
                .doOnComplete(() -> log.info("Productos de ejemplo cargados"))
                .blockLast();
    }
}
