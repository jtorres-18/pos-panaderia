package co.panaderia.pos.impresion;

import static org.assertj.core.api.Assertions.assertThat;

import co.panaderia.pos.caja.aplicacion.ResumenDeCierre;
import co.panaderia.pos.caja.aplicacion.TotalesDeVentas;
import co.panaderia.pos.caja.dominio.Turno;
import co.panaderia.pos.impresion.aplicacion.DatosDelNegocio;
import co.panaderia.pos.impresion.aplicacion.Impresion;
import co.panaderia.pos.impresion.aplicacion.Tirillas;
import co.panaderia.pos.ventas.dominio.LineaDeVenta;
import co.panaderia.pos.ventas.dominio.MedioDePago;
import co.panaderia.pos.ventas.dominio.Venta;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TirillasTest {

    private static final int COLUMNAS = 48;
    private static final Instant AHORA = Instant.parse("2026-12-08T12:42:00Z"); // 07:42 en Bogotá

    private static final DatosDelNegocio NEGOCIO = new DatosDelNegocio(
            "Panadería de Ejemplo", "900.000.000-0", "Calle 00 # 00-00", "300 000 0000",
            "¡Gracias por su compra!", "No responsable de IVA");

    private final Tirillas tirillas = new Tirillas(NEGOCIO, COLUMNAS);

    private static Venta venta(MedioDePago medio, long recibido, LineaDeVenta... lineas) {
        return Venta.nueva(UUID.randomUUID(), "Cajero Prueba", List.of(lineas), medio, recibido, AHORA).conNumero(123);
    }

    @Test
    void laTirillaDeVentaLlevaEncabezadoProductosTotalYVueltas() {
        Impresion impresion = tirillas.deVenta(venta(MedioDePago.EFECTIVO, 10_000,
                new LineaDeVenta("Pan de prueba", 2, 1_000),
                new LineaDeVenta("Café de prueba", 1, 2_500)), true);

        assertThat(impresion.texto())
                .contains("Panadería de Ejemplo", "NIT 900.000.000-0", "Tel. 300 000 0000", "No responsable de IVA")
                .contains("Venta #000123", "08/12/2026 07:42", "Atendió: Cajero Prueba")
                .contains("2 x Pan de prueba", "$2.000", "1 x Café de prueba", "$2.500")
                .contains("TOTAL", "$4.500", "Efectivo", "$10.000", "Vueltas", "$5.500")
                .contains("¡Gracias por su compra!");
    }

    @Test
    void ningunaLineaPasaDelAnchoDelPapel() {
        Impresion impresion = tirillas.deVenta(venta(MedioDePago.EFECTIVO, 100_000,
                new LineaDeVenta("Un producto con un nombre larguísimo que no cabe en una sola línea de la tirilla", 12, 1_250)),
                false);

        impresion.texto().lines().forEach(linea -> assertThat(linea.length()).isLessThanOrEqualTo(COLUMNAS));
        assertThat(impresion.texto()).contains("$15.000");
    }

    @Test
    void laTransferenciaNoMuestraVueltas() {
        Impresion impresion = tirillas.deVenta(venta(MedioDePago.TRANSFERENCIA, 0,
                new LineaDeVenta("Pan de prueba", 1, 3_000)), false);

        assertThat(impresion.texto()).contains("Transferencia").doesNotContain("Vueltas");
    }

    @Test
    void soloAbreElCajonCuandoSePide() {
        Venta venta = venta(MedioDePago.EFECTIVO, 5_000, new LineaDeVenta("Pan de prueba", 1, 1_000));
        int[] pulso = {0x1B, 0x70, 0x00, 0x19, 0xFA};

        assertThat(EscPosTest.contiene(tirillas.deVenta(venta, true).datos(), pulso)).isTrue();
        assertThat(EscPosTest.contiene(tirillas.deVenta(venta, false).datos(), pulso)).isFalse();
    }

    @Test
    void laTirillaDeCierreMuestraElCuadre() {
        Turno turno = Turno.abrir("Cajero Prueba", 50_000, AHORA).cerrar(54_000, 4_500, AHORA.plusSeconds(8 * 3600));
        var totales = new TotalesDeVentas.Totales(4_500, 3_000, 2);

        Impresion impresion = tirillas.deCierre(new ResumenDeCierre(turno, totales));

        assertThat(impresion.texto())
                .contains("CIERRE DE CAJA", "Cajero: Cajero Prueba")
                .contains("Ventas en efectivo", "$4.500", "Ventas por transferencia", "$3.000", "Total vendido", "$7.500")
                .contains("Efectivo esperado", "$54.500", "Efectivo contado", "$54.000")
                .contains("Falta", "$500");
    }

    @Test
    void siCuadraElCierreDiceCuadra() {
        Turno turno = Turno.abrir("Cajero Prueba", 1_000, AHORA).cerrar(1_000, 0, AHORA);

        Impresion impresion = tirillas.deCierre(new ResumenDeCierre(turno, new TotalesDeVentas.Totales(0, 0, 0)));

        assertThat(impresion.texto()).contains("Cuadra");
    }
}
