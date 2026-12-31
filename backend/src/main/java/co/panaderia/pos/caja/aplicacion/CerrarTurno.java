package co.panaderia.pos.caja.aplicacion;

import co.panaderia.pos.compartido.dominio.ReglaDeNegocioException;
import java.time.Clock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

public class CerrarTurno {

    private static final Logger log = LoggerFactory.getLogger(CerrarTurno.class);

    private final TurnoRepositorio turnos;
    private final TotalesDeVentas totales;
    private final ImpresionDeCierre impresion;
    private final Clock reloj;

    public CerrarTurno(TurnoRepositorio turnos, TotalesDeVentas totales, ImpresionDeCierre impresion, Clock reloj) {
        this.turnos = turnos;
        this.totales = totales;
        this.impresion = impresion;
        this.reloj = reloj;
    }

    public Mono<ResultadoDeCierre> ejecutar(long efectivoContado) {
        return turnos.buscarAbierto()
                .switchIfEmpty(Mono.error(new ReglaDeNegocioException("No hay una caja abierta")))
                .flatMap(turno -> totales.delTurno(turno.id()).flatMap(t -> {
                    var cerrado = turno.cerrar(efectivoContado, t.efectivo(), reloj.instant());
                    return turnos.guardar(cerrado).map(guardado -> new ResumenDeCierre(guardado, t));
                }))
                .flatMap(resumen -> impresion.imprimir(resumen)
                        .thenReturn(true)
                        .onErrorResume(error -> {
                            log.error("No se pudo imprimir el cierre de caja", error);
                            return Mono.just(false);
                        })
                        .map(impreso -> new ResultadoDeCierre(resumen, impreso)));
    }
}
