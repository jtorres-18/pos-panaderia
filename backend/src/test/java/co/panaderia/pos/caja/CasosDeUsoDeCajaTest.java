package co.panaderia.pos.caja;

import static org.assertj.core.api.Assertions.assertThat;

import co.panaderia.pos.caja.aplicacion.AbrirTurno;
import co.panaderia.pos.caja.aplicacion.CerrarTurno;
import co.panaderia.pos.caja.aplicacion.ConsultarTurnoActual;
import co.panaderia.pos.caja.aplicacion.ImpresionDeCierre;
import co.panaderia.pos.caja.aplicacion.ResumenDeCierre;
import co.panaderia.pos.caja.aplicacion.TotalesDeVentas;
import co.panaderia.pos.caja.aplicacion.TurnoRepositorio;
import co.panaderia.pos.caja.dominio.EstadoTurno;
import co.panaderia.pos.caja.dominio.Turno;
import co.panaderia.pos.compartido.dominio.ReglaDeNegocioException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class CasosDeUsoDeCajaTest {

    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-12-08T12:00:00Z"), ZoneOffset.UTC);

    /** Guarda en memoria en lugar de PostgreSQL. */
    static class TurnosEnMemoria implements TurnoRepositorio {
        Turno guardado;

        @Override
        public Mono<Turno> guardar(Turno turno) {
            guardado = turno;
            return Mono.just(turno);
        }

        @Override
        public Mono<Turno> buscarAbierto() {
            return guardado != null && guardado.estado() == EstadoTurno.ABIERTO ? Mono.just(guardado) : Mono.empty();
        }
    }

    static class ImpresionFalsa implements ImpresionDeCierre {
        boolean falla;
        int impresiones;

        @Override
        public Mono<Void> imprimir(ResumenDeCierre resumen) {
            impresiones++;
            return falla ? Mono.error(new IllegalStateException("sin papel")) : Mono.empty();
        }
    }

    private final TotalesDeVentas totales = turnoId -> Mono.just(new TotalesDeVentas.Totales(4_500, 3_000, 2));

    private TurnosEnMemoria turnos;
    private ImpresionFalsa impresion;
    private AbrirTurno abrir;
    private CerrarTurno cerrar;

    @BeforeEach
    void preparar() {
        turnos = new TurnosEnMemoria();
        impresion = new ImpresionFalsa();
        abrir = new AbrirTurno(turnos, RELOJ);
        cerrar = new CerrarTurno(turnos, totales, impresion, RELOJ);
    }

    @Test
    void abreLaCajaConLaBase() {
        StepVerifier.create(abrir.ejecutar("Ana", 50_000))
                .assertNext(turno -> {
                    assertThat(turno.cajero()).isEqualTo("Ana");
                    assertThat(turno.baseInicial()).isEqualTo(50_000);
                    assertThat(turno.abiertoEn()).isEqualTo(RELOJ.instant());
                })
                .verifyComplete();
    }

    @Test
    void noAbreUnaSegundaCajaSiYaHayUnaAbierta() {
        abrir.ejecutar("Ana", 0).block();

        StepVerifier.create(abrir.ejecutar("Luis", 0))
                .expectErrorSatisfies(error -> {
                    assertThat(error).isInstanceOf(ReglaDeNegocioException.class);
                    assertThat(error.getMessage()).contains("Ya hay una caja abierta por Ana");
                })
                .verify();
    }

    @Test
    void consultaElTurnoActualSoloMientrasEstaAbierto() {
        var consultar = new ConsultarTurnoActual(turnos);
        StepVerifier.create(consultar.ejecutar()).verifyComplete();

        abrir.ejecutar("Ana", 0).block();
        StepVerifier.create(consultar.ejecutar()).expectNextCount(1).verifyComplete();

        cerrar.ejecutar(0).block();
        StepVerifier.create(consultar.ejecutar()).verifyComplete();
    }

    @Test
    void cierraConElArqueoYImprime() {
        abrir.ejecutar("Ana", 50_000).block();

        StepVerifier.create(cerrar.ejecutar(54_000))
                .assertNext(resultado -> {
                    Turno turno = resultado.resumen().turno();
                    assertThat(turno.estado()).isEqualTo(EstadoTurno.CERRADO);
                    assertThat(turno.efectivoEsperado()).isEqualTo(54_500);
                    assertThat(turno.diferencia()).isEqualTo(-500);
                    assertThat(resultado.resumen().totales().transferencias()).isEqualTo(3_000);
                    assertThat(resultado.impreso()).isTrue();
                })
                .verifyComplete();
        assertThat(impresion.impresiones).isEqualTo(1);
    }

    @Test
    void siFallaLaImpresoraElCierreIgualQuedaGuardado() {
        impresion.falla = true;
        abrir.ejecutar("Ana", 50_000).block();

        StepVerifier.create(cerrar.ejecutar(54_500))
                .assertNext(resultado -> assertThat(resultado.impreso()).isFalse())
                .verifyComplete();
        assertThat(turnos.guardado.estado()).isEqualTo(EstadoTurno.CERRADO);
    }

    @Test
    void noSePuedeCerrarSiNoHayCajaAbierta() {
        StepVerifier.create(cerrar.ejecutar(0))
                .expectErrorSatisfies(error -> assertThat(error.getMessage()).contains("No hay una caja abierta"))
                .verify();
    }

    @Test
    void elIdDelTurnoSePasaAlConsultarLasVentas() {
        UUID[] consultado = new UUID[1];
        TotalesDeVentas espia = turnoId -> {
            consultado[0] = turnoId;
            return Mono.just(new TotalesDeVentas.Totales(0, 0, 0));
        };
        Turno abierto = abrir.ejecutar("Ana", 0).block();

        new CerrarTurno(turnos, espia, impresion, RELOJ).ejecutar(0).block();

        assertThat(consultado[0]).isEqualTo(abierto.id());
    }
}
