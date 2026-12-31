package co.panaderia.pos.caja.aplicacion;

import co.panaderia.pos.caja.dominio.Turno;
import reactor.core.publisher.Mono;

/** Puerto de salida: dónde se guardan los turnos. */
public interface TurnoRepositorio {

    /** Inserta el turno si es nuevo o lo actualiza si ya existe. */
    Mono<Turno> guardar(Turno turno);

    /** Vacío si no hay ninguna caja abierta. */
    Mono<Turno> buscarAbierto();
}
