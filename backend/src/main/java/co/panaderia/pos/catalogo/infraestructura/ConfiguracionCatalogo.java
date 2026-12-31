package co.panaderia.pos.catalogo.infraestructura;

import co.panaderia.pos.catalogo.aplicacion.CrearProducto;
import co.panaderia.pos.catalogo.aplicacion.ListarProductos;
import co.panaderia.pos.catalogo.aplicacion.ProductoRepositorio;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ConfiguracionCatalogo {

    @Bean
    ListarProductos listarProductos(ProductoRepositorio productos) {
        return new ListarProductos(productos);
    }

    @Bean
    CrearProducto crearProducto(ProductoRepositorio productos) {
        return new CrearProducto(productos);
    }
}
