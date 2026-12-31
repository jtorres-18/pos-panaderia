package co.panaderia.pos.ventas;

import static org.assertj.core.api.Assertions.assertThat;

import co.panaderia.pos.compartido.dominio.ReglaDeNegocioException;
import co.panaderia.pos.ventas.aplicacion.CajaAbierta;
import co.panaderia.pos.ventas.aplicacion.ImpresionDeVenta;
import co.panaderia.pos.ventas.aplicacion.RegistrarVenta;
import co.panaderia.pos.ventas.aplicacion.VentaRepositorio;
import co.panaderia.pos.ventas.dominio.LineaDeVenta;
import co.panaderia.pos.ventas.dominio.MedioDePago;
import co.panaderia.pos.ventas.dominio.Venta;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class RegistrarVentaTest {

    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-12-08T12:00:00Z"), ZoneOffset.UTC);
    private static final UUID TURNO = UUID.randomUUID();
    private static final List<LineaDeVenta> LINEAS = List.of(new LineaDeVenta("Pan de prueba", 3, 1_500));

    static class VentasEnMemoria implements VentaRepositorio {
        final List<Venta> guardadas = new ArrayList<>();

        @Override
        public Mono<Venta> guardar(Venta venta) {
            guardadas.add(venta);
            return Mono.just(venta.conNumero(guardadas.size()));
        }
    }

    static class ImpresionFalsa implements ImpresionDeVenta {
        boolean falla;
        final List<Boolean> cajonAbierto = new ArrayList<>();

        @Override
        public Mono<Void> imprimir(Venta venta, boolean abrirCajon) {
            cajonAbierto.add(abrirCajon);
            return falla ? Mono.error(new IllegalStateException("impresora apagada")) : Mono.empty();
        }
    }

    private CajaAbierta cajaAbierta = () -> Mono.just(new CajaAbierta.TurnoActual(TURNO, "Ana"));
    private VentasEnMemoria ventas;
    private ImpresionFalsa impresion;

    @BeforeEach
    void preparar() {
        ventas = new VentasEnMemoria();
        impresion = new ImpresionFalsa();
    }

    private RegistrarVenta casoDeUso() {
        return new RegistrarVenta(cajaAbierta, ventas, impresion, RELOJ);
    }

    @Test
    void registraLaVentaEnElTurnoAbiertoConElCajeroDelTurno() {
        StepVerifier.create(casoDeUso().ejecutar(LINEAS, MedioDePago.EFECTIVO, 10_000))
                .assertNext(resultado -> {
                    Venta venta = resultado.venta();
                    assertThat(venta.numero()).isEqualTo(1);
                    assertThat(venta.turnoId()).isEqualTo(TURNO);
                    assertThat(venta.cajero()).isEqualTo("Ana");
                    assertThat(venta.total()).isEqualTo(4_500);
                    assertThat(venta.vueltas()).isEqualTo(5_500);
                    assertThat(resultado.impresa()).isTrue();
                })
                .verifyComplete();
    }

    @Test
    void enEfectivoAbreElCajon() {
        casoDeUso().ejecutar(LINEAS, MedioDePago.EFECTIVO, 5_000).block();

        assertThat(impresion.cajonAbierto).containsExactly(true);
    }

    @Test
    void porTransferenciaNoAbreElCajon() {
        casoDeUso().ejecutar(LINEAS, MedioDePago.TRANSFERENCIA, 0).block();

        assertThat(impresion.cajonAbierto).containsExactly(false);
    }

    @Test
    void noVendeConLaCajaCerrada() {
        cajaAbierta = Mono::empty;

        StepVerifier.create(casoDeUso().ejecutar(LINEAS, MedioDePago.EFECTIVO, 10_000))
                .expectErrorSatisfies(error -> {
                    assertThat(error).isInstanceOf(ReglaDeNegocioException.class);
                    assertThat(error.getMessage()).contains("Abre la caja");
                })
                .verify();
        assertThat(ventas.guardadas).isEmpty();
    }

    @Test
    void siElEfectivoNoAlcanzaNoGuardaNiImprime() {
        StepVerifier.create(casoDeUso().ejecutar(LINEAS, MedioDePago.EFECTIVO, 1_000))
                .expectError(ReglaDeNegocioException.class)
                .verify();
        assertThat(ventas.guardadas).isEmpty();
        assertThat(impresion.cajonAbierto).isEmpty();
    }

    @Test
    void siFallaLaImpresoraLaVentaIgualQuedaGuardada() {
        impresion.falla = true;

        StepVerifier.create(casoDeUso().ejecutar(LINEAS, MedioDePago.EFECTIVO, 5_000))
                .assertNext(resultado -> assertThat(resultado.impresa()).isFalse())
                .verifyComplete();
        assertThat(ventas.guardadas).hasSize(1);
    }
}
