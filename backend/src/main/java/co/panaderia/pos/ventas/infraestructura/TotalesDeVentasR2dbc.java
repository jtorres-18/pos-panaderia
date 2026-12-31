package co.panaderia.pos.ventas.infraestructura;

import co.panaderia.pos.caja.aplicacion.TotalesDeVentas;
import java.util.UUID;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

/** Le responde a caja cuánto se vendió en un turno, sin que caja conozca las tablas de ventas. */
@Repository
class TotalesDeVentasR2dbc implements TotalesDeVentas {

    private final DatabaseClient db;

    TotalesDeVentasR2dbc(DatabaseClient db) {
        this.db = db;
    }

    @Override
    public Mono<Totales> delTurno(UUID turnoId) {
        return db.sql("""
                SELECT
                    COALESCE(SUM(total) FILTER (WHERE medio_pago = 'EFECTIVO'), 0)::bigint AS efectivo,
                    COALESCE(SUM(total) FILTER (WHERE medio_pago = 'TRANSFERENCIA'), 0)::bigint AS transferencias,
                    COUNT(*)::int AS cantidad
                FROM venta
                WHERE turno_id = :turno AND estado = 'COMPLETADA'
                """)
                .bind("turno", turnoId)
                .map((fila, metadatos) -> new Totales(
                        fila.get("efectivo", Long.class),
                        fila.get("transferencias", Long.class),
                        fila.get("cantidad", Integer.class)))
                .one();
    }
}
