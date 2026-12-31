package co.panaderia.pos.caja;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import co.panaderia.pos.caja.dominio.EstadoTurno;
import co.panaderia.pos.caja.dominio.Turno;
import co.panaderia.pos.compartido.dominio.ReglaDeNegocioException;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class TurnoTest {

    private static final Instant AHORA = Instant.parse("2026-12-08T12:00:00Z");

    @Test
    void abrirGuardaElCajeroSinEspaciosYLaBase() {
        Turno turno = Turno.abrir("  Ana ", 50_000, AHORA);

        assertThat(turno.cajero()).isEqualTo("Ana");
        assertThat(turno.baseInicial()).isEqualTo(50_000);
        assertThat(turno.estado()).isEqualTo(EstadoTurno.ABIERTO);
        assertThat(turno.cerradoEn()).isNull();
    }

    @Test
    void noSePuedeAbrirSinCajero() {
        assertThatThrownBy(() -> Turno.abrir("  ", 0, AHORA)).isInstanceOf(ReglaDeNegocioException.class);
    }

    @Test
    void noSePuedeAbrirConBaseNegativa() {
        assertThatThrownBy(() -> Turno.abrir("Ana", -1, AHORA)).isInstanceOf(ReglaDeNegocioException.class);
    }

    @Test
    void cerrarCalculaElEfectivoEsperadoYLaDiferencia() {
        Turno cerrado = Turno.abrir("Ana", 50_000, AHORA).cerrar(54_000, 4_500, AHORA.plusSeconds(3600));

        assertThat(cerrado.estado()).isEqualTo(EstadoTurno.CERRADO);
        assertThat(cerrado.efectivoEsperado()).isEqualTo(54_500);
        assertThat(cerrado.efectivoContado()).isEqualTo(54_000);
        assertThat(cerrado.diferencia()).isEqualTo(-500);
    }

    @Test
    void siSobraEfectivoLaDiferenciaEsPositiva() {
        Turno cerrado = Turno.abrir("Ana", 10_000, AHORA).cerrar(12_000, 1_000, AHORA);

        assertThat(cerrado.diferencia()).isEqualTo(1_000);
    }

    @Test
    void noSeCierraDosVeces() {
        Turno cerrado = Turno.abrir("Ana", 0, AHORA).cerrar(0, 0, AHORA);

        assertThatThrownBy(() -> cerrado.cerrar(0, 0, AHORA)).isInstanceOf(ReglaDeNegocioException.class);
    }

    @Test
    void noSeCierraConEfectivoNegativo() {
        Turno turno = Turno.abrir("Ana", 0, AHORA);

        assertThatThrownBy(() -> turno.cerrar(-1, 0, AHORA)).isInstanceOf(ReglaDeNegocioException.class);
    }
}
