package co.panaderia.pos.caja.infraestructura;

import static co.panaderia.pos.compartido.infraestructura.Enlaces.enlazar;

import co.panaderia.pos.caja.aplicacion.TurnoRepositorio;
import co.panaderia.pos.caja.dominio.EstadoTurno;
import co.panaderia.pos.caja.dominio.Turno;
import co.panaderia.pos.compartido.dominio.ReglaDeNegocioException;
import java.time.Instant;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
class TurnoRepositorioR2dbc implements TurnoRepositorio {

    private static final String COLUMNAS =
            "id, cajero, base_inicial, abierto_en, cerrado_en, efectivo_contado, efectivo_esperado, estado";

    private final DatabaseClient db;

    TurnoRepositorioR2dbc(DatabaseClient db) {
        this.db = db;
    }

    @Override
    public Mono<Turno> guardar(Turno turno) {
        var consulta = db.sql("""
                INSERT INTO turno (id, cajero, base_inicial, abierto_en, cerrado_en, efectivo_contado, efectivo_esperado, estado)
                VALUES (:id, :cajero, :base, :abierto, :cerrado, :contado, :esperado, :estado)
                ON CONFLICT (id) DO UPDATE SET
                    cerrado_en = EXCLUDED.cerrado_en,
                    efectivo_contado = EXCLUDED.efectivo_contado,
                    efectivo_esperado = EXCLUDED.efectivo_esperado,
                    estado = EXCLUDED.estado
                """)
                .bind("id", turno.id())
                .bind("cajero", turno.cajero())
                .bind("base", turno.baseInicial())
                .bind("abierto", turno.abiertoEn())
                .bind("estado", turno.estado().name());
        consulta = enlazar(consulta, "cerrado", turno.cerradoEn(), Instant.class);
        consulta = enlazar(consulta, "contado", turno.efectivoContado(), Long.class);
        consulta = enlazar(consulta, "esperado", turno.efectivoEsperado(), Long.class);
        return consulta.fetch().rowsUpdated()
                .thenReturn(turno)
                .onErrorMap(DataIntegrityViolationException.class,
                        e -> new ReglaDeNegocioException("Ya hay una caja abierta"));
    }

    @Override
    public Mono<Turno> buscarAbierto() {
        return db.sql("SELECT " + COLUMNAS + " FROM turno WHERE estado = 'ABIERTO'")
                .map((fila, metadatos) -> new Turno(
                        fila.get("id", UUID.class),
                        fila.get("cajero", String.class),
                        fila.get("base_inicial", Long.class),
                        fila.get("abierto_en", Instant.class),
                        fila.get("cerrado_en", Instant.class),
                        fila.get("efectivo_contado", Long.class),
                        fila.get("efectivo_esperado", Long.class),
                        EstadoTurno.valueOf(fila.get("estado", String.class))))
                .one();
    }
}
