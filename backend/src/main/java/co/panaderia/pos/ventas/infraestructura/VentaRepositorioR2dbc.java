package co.panaderia.pos.ventas.infraestructura;

import co.panaderia.pos.ventas.aplicacion.VentaRepositorio;
import co.panaderia.pos.ventas.dominio.LineaDeVenta;
import co.panaderia.pos.ventas.dominio.Venta;
import java.util.List;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
class VentaRepositorioR2dbc implements VentaRepositorio {

    private final DatabaseClient db;
    private final TransactionalOperator transaccion;

    VentaRepositorioR2dbc(DatabaseClient db, TransactionalOperator transaccion) {
        this.db = db;
        this.transaccion = transaccion;
    }

    /** La venta y sus líneas se guardan juntas o no se guarda nada. */
    @Override
    public Mono<Venta> guardar(Venta venta) {
        Mono<Long> numero = db.sql("""
                INSERT INTO venta (id, turno_id, cajero, fecha, medio_pago, recibido, total, vueltas, estado)
                VALUES (:id, :turno, :cajero, :fecha, :medio, :recibido, :total, :vueltas, :estado)
                RETURNING numero
                """)
                .bind("id", venta.id())
                .bind("turno", venta.turnoId())
                .bind("cajero", venta.cajero())
                .bind("fecha", venta.fecha())
                .bind("medio", venta.medioDePago().name())
                .bind("recibido", venta.recibido())
                .bind("total", venta.total())
                .bind("vueltas", venta.vueltas())
                .bind("estado", venta.estado().name())
                .map((fila, metadatos) -> fila.get("numero", Long.class))
                .one();

        return transaccion.transactional(
                numero.flatMap(n -> guardarLineas(venta).thenReturn(venta.conNumero(n))));
    }

    private Mono<Void> guardarLineas(Venta venta) {
        List<LineaDeVenta> lineas = venta.lineas();
        return Flux.range(0, lineas.size())
                .concatMap(posicion -> {
                    LineaDeVenta linea = lineas.get(posicion);
                    return db.sql("""
                            INSERT INTO venta_linea (venta_id, posicion, descripcion, cantidad, precio_unitario)
                            VALUES (:venta, :posicion, :descripcion, :cantidad, :precio)
                            """)
                            .bind("venta", venta.id())
                            .bind("posicion", posicion)
                            .bind("descripcion", linea.descripcion())
                            .bind("cantidad", linea.cantidad())
                            .bind("precio", linea.precioUnitario())
                            .fetch().rowsUpdated();
                })
                .then();
    }
}
