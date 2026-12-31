package co.panaderia.pos.caja.aplicacion;

import co.panaderia.pos.caja.dominio.Turno;
import co.panaderia.pos.compartido.dominio.ReglaDeNegocioException;
import java.time.Clock;
import reactor.core.publisher.Mono;

public class AbrirTurno {

    private final TurnoRepositorio turnos;
    private final Clock reloj;

    public AbrirTurno(TurnoRepositorio turnos, Clock reloj) {
        this.turnos = turnos;
        this.reloj = reloj;
    }

    public Mono<Turno> ejecutar(String cajero, long baseInicial) {
        return turnos.buscarAbierto()
                .flatMap(abierto -> Mono.<Turno>error(new ReglaDeNegocioException(
                        "Ya hay una caja abierta por " + abierto.cajero() + ". Ciérrala antes de abrir otra.")))
                .switchIfEmpty(Mono.defer(() -> turnos.guardar(Turno.abrir(cajero, baseInicial, reloj.instant()))));
    }
}
