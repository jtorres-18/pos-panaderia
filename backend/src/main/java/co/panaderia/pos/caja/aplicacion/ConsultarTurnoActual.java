package co.panaderia.pos.caja.aplicacion;

import co.panaderia.pos.caja.dominio.Turno;
import reactor.core.publisher.Mono;

public class ConsultarTurnoActual {

    private final TurnoRepositorio turnos;

    public ConsultarTurnoActual(TurnoRepositorio turnos) {
        this.turnos = turnos;
    }

    /** Vacío si la caja está cerrada. */
    public Mono<Turno> ejecutar() {
        return turnos.buscarAbierto();
    }
}
