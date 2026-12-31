package co.panaderia.pos.caja.aplicacion;

import java.util.UUID;
import reactor.core.publisher.Mono;

/** Puerto de salida: cuánto se vendió en un turno. Lo implementa el módulo de ventas. */
public interface TotalesDeVentas {

    Mono<Totales> delTurno(UUID turnoId);

    record Totales(long efectivo, long transferencias, int cantidadDeVentas) {

        public long total() {
            return efectivo + transferencias;
        }
    }
}
