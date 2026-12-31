package co.panaderia.pos.catalogo.infraestructura;

import co.panaderia.pos.catalogo.aplicacion.ProductoRepositorio;
import co.panaderia.pos.catalogo.dominio.Producto;
import co.panaderia.pos.compartido.dominio.ReglaDeNegocioException;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
class ProductoRepositorioR2dbc implements ProductoRepositorio {

    private final DatabaseClient db;

    ProductoRepositorioR2dbc(DatabaseClient db) {
        this.db = db;
    }

    @Override
    public Mono<Producto> guardar(Producto producto) {
        return db.sql("""
                INSERT INTO producto (id, nombre, precio, categoria, activo)
                VALUES (:id, :nombre, :precio, :categoria, :activo)
                """)
                .bind("id", producto.id())
                .bind("nombre", producto.nombre())
                .bind("precio", producto.precio())
                .bind("categoria", producto.categoria())
                .bind("activo", producto.activo())
                .fetch().rowsUpdated()
                .thenReturn(producto)
                .onErrorMap(DataIntegrityViolationException.class,
                        e -> new ReglaDeNegocioException("Ya existe un producto con el nombre " + producto.nombre()));
    }

    @Override
    public Flux<Producto> listarActivos() {
        return db.sql("SELECT id, nombre, precio, categoria, activo FROM producto WHERE activo ORDER BY categoria, nombre")
                .map((fila, metadatos) -> new Producto(
                        fila.get("id", UUID.class),
                        fila.get("nombre", String.class),
                        fila.get("precio", Long.class),
                        fila.get("categoria", String.class),
                        fila.get("activo", Boolean.class)))
                .all();
    }

    @Override
    public Mono<Long> contar() {
        return db.sql("SELECT COUNT(*) AS cantidad FROM producto")
                .map((fila, metadatos) -> fila.get("cantidad", Long.class))
                .one();
    }
}
