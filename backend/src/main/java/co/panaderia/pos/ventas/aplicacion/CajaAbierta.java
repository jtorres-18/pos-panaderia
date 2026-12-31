package co.panaderia.pos.ventas.aplicacion;

import java.util.UUID;
import reactor.core.publisher.Mono;

/** Puerto de salida: ¿hay una caja abierta y quién la tiene? Lo implementa el módulo de caja. */
public interface CajaAbierta {

    /** Vacío si la caja está cerrada. */
    Mono<TurnoActual> turnoActual();

    record TurnoActual(UUID id, String cajero) {
    }
}
