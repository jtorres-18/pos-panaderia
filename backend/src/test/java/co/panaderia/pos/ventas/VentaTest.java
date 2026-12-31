package co.panaderia.pos.ventas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import co.panaderia.pos.compartido.dominio.ReglaDeNegocioException;
import co.panaderia.pos.ventas.dominio.EstadoDeVenta;
import co.panaderia.pos.ventas.dominio.LineaDeVenta;
import co.panaderia.pos.ventas.dominio.MedioDePago;
import co.panaderia.pos.ventas.dominio.Venta;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class VentaTest {

    private static final Instant AHORA = Instant.parse("2026-12-08T12:00:00Z");
    private static final UUID TURNO = UUID.randomUUID();

    private static final List<LineaDeVenta> LINEAS = List.of(
            new LineaDeVenta("Pan de prueba", 2, 1_000),
            new LineaDeVenta("Café de prueba", 1, 2_500));

    @Test
    void elTotalEsLaSumaDeLosSubtotales() {
        Venta venta = Venta.nueva(TURNO, "Ana", LINEAS, MedioDePago.TRANSFERENCIA, 0, AHORA);

        assertThat(venta.total()).isEqualTo(4_500);
        assertThat(venta.estado()).isEqualTo(EstadoDeVenta.COMPLETADA);
    }

    @Test
    void enEfectivoCalculaLasVueltas() {
        Venta venta = Venta.nueva(TURNO, "Ana", LINEAS, MedioDePago.EFECTIVO, 10_000, AHORA);

        assertThat(venta.recibido()).isEqualTo(10_000);
        assertThat(venta.vueltas()).isEqualTo(5_500);
    }

    @Test
    void enEfectivoPuedePagarExacto() {
        Venta venta = Venta.nueva(TURNO, "Ana", LINEAS, MedioDePago.EFECTIVO, 4_500, AHORA);

        assertThat(venta.vueltas()).isZero();
    }

    @Test
    void enEfectivoNoAceptaMenosDelTotal() {
        assertThatThrownBy(() -> Venta.nueva(TURNO, "Ana", LINEAS, MedioDePago.EFECTIVO, 4_000, AHORA))
                .isInstanceOf(ReglaDeNegocioException.class)
                .hasMessageContaining("no alcanza");
    }

    @Test
    void porTransferenciaSePagaExactoYNoHayVueltas() {
        Venta venta = Venta.nueva(TURNO, "Ana", LINEAS, MedioDePago.TRANSFERENCIA, 99_999, AHORA);

        assertThat(venta.recibido()).isEqualTo(4_500);
        assertThat(venta.vueltas()).isZero();
    }

    @Test
    void noSeVendeSinProductos() {
        assertThatThrownBy(() -> Venta.nueva(TURNO, "Ana", List.of(), MedioDePago.EFECTIVO, 0, AHORA))
                .isInstanceOf(ReglaDeNegocioException.class);
    }

    @Test
    void noSeVendeSinMedioDePago() {
        assertThatThrownBy(() -> Venta.nueva(TURNO, "Ana", LINEAS, null, 0, AHORA))
                .isInstanceOf(ReglaDeNegocioException.class);
    }

    @Test
    void laLineaExigeCantidadPositivaYPrecioNoNegativo() {
        assertThatThrownBy(() -> new LineaDeVenta("Pan", 0, 500)).isInstanceOf(ReglaDeNegocioException.class);
        assertThatThrownBy(() -> new LineaDeVenta("Pan", 1, -1)).isInstanceOf(ReglaDeNegocioException.class);
        assertThatThrownBy(() -> new LineaDeVenta(" ", 1, 500)).isInstanceOf(ReglaDeNegocioException.class);
    }

    @Test
    void conNumeroAsignaElConsecutivoSinCambiarLoDemas() {
        Venta venta = Venta.nueva(TURNO, "Ana", LINEAS, MedioDePago.EFECTIVO, 5_000, AHORA).conNumero(42);

        assertThat(venta.numero()).isEqualTo(42);
        assertThat(venta.total()).isEqualTo(4_500);
    }
}
