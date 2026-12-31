package co.panaderia.pos.caja.infraestructura;

import co.panaderia.pos.caja.aplicacion.TurnoRepositorio;
import co.panaderia.pos.ventas.aplicacion.CajaAbierta;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/** Responde a ventas la pregunta "¿hay caja abierta?" sin que ventas conozca el modelo de caja. */
@Component
class CajaAbiertaAdaptador implements CajaAbierta {

    private final TurnoRepositorio turnos;

    CajaAbiertaAdaptador(TurnoRepositorio turnos) {
        this.turnos = turnos;
    }

    @Override
    public Mono<TurnoActual> turnoActual() {
        return turnos.buscarAbierto().map(turno -> new TurnoActual(turno.id(), turno.cajero()));
    }
}
