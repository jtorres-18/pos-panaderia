package co.panaderia.pos.caja.infraestructura;

import co.panaderia.pos.caja.aplicacion.AbrirTurno;
import co.panaderia.pos.caja.aplicacion.CerrarTurno;
import co.panaderia.pos.caja.aplicacion.ConsultarTurnoActual;
import co.panaderia.pos.caja.aplicacion.ResultadoDeCierre;
import co.panaderia.pos.caja.dominio.Turno;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/caja")
class CajaController {

    private final AbrirTurno abrirTurno;
    private final CerrarTurno cerrarTurno;
    private final ConsultarTurnoActual consultarTurnoActual;

    CajaController(AbrirTurno abrirTurno, CerrarTurno cerrarTurno, ConsultarTurnoActual consultarTurnoActual) {
        this.abrirTurno = abrirTurno;
        this.cerrarTurno = cerrarTurno;
        this.consultarTurnoActual = consultarTurnoActual;
    }

    record AbrirPeticion(String cajero, long baseInicial) {
    }

    record CerrarPeticion(long efectivoContado) {
    }

    record TurnoRespuesta(UUID id, String cajero, long baseInicial, Instant abiertoEn, String estado) {
        static TurnoRespuesta de(Turno turno) {
            return new TurnoRespuesta(turno.id(), turno.cajero(), turno.baseInicial(), turno.abiertoEn(),
                    turno.estado().name());
        }
    }

    record CierreRespuesta(String cajero, Instant abiertoEn, Instant cerradoEn, long baseInicial,
                           int cantidadDeVentas, long ventasEnEfectivo, long ventasPorTransferencia,
                           long efectivoEsperado, long efectivoContado, long diferencia, boolean impreso) {
        static CierreRespuesta de(ResultadoDeCierre resultado) {
            var turno = resultado.resumen().turno();
            var totales = resultado.resumen().totales();
            return new CierreRespuesta(turno.cajero(), turno.abiertoEn(), turno.cerradoEn(), turno.baseInicial(),
                    totales.cantidadDeVentas(), totales.efectivo(), totales.transferencias(),
                    turno.efectivoEsperado(), turno.efectivoContado(), turno.diferencia(), resultado.impreso());
        }
    }

    @PostMapping("/abrir")
    Mono<TurnoRespuesta> abrir(@RequestBody AbrirPeticion peticion) {
        return abrirTurno.ejecutar(peticion.cajero(), peticion.baseInicial()).map(TurnoRespuesta::de);
    }

    /** 200 con el turno si la caja está abierta; 204 si está cerrada. */
    @GetMapping("/actual")
    Mono<ResponseEntity<TurnoRespuesta>> actual() {
        return consultarTurnoActual.ejecutar()
                .map(turno -> ResponseEntity.ok(TurnoRespuesta.de(turno)))
                .defaultIfEmpty(ResponseEntity.noContent().build());
    }

    @PostMapping("/cerrar")
    Mono<CierreRespuesta> cerrar(@RequestBody CerrarPeticion peticion) {
        return cerrarTurno.ejecutar(peticion.efectivoContado()).map(CierreRespuesta::de);
    }
}
