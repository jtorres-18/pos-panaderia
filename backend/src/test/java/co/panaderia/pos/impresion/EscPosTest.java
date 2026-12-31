package co.panaderia.pos.impresion;

import static org.assertj.core.api.Assertions.assertThat;

import co.panaderia.pos.impresion.dominio.EscPos;
import org.junit.jupiter.api.Test;

class EscPosTest {

    static boolean contiene(byte[] datos, int... secuencia) {
        buscar:
        for (int i = 0; i + secuencia.length <= datos.length; i++) {
            for (int j = 0; j < secuencia.length; j++) {
                if ((datos[i + j] & 0xFF) != secuencia[j]) {
                    continue buscar;
                }
            }
            return true;
        }
        return false;
    }

    @Test
    void inicializarReiniciaLaImpresoraYElijeLaTablaPc850() {
        byte[] datos = new EscPos().inicializar().bytes();

        assertThat(contiene(datos, 0x1B, 0x40)).isTrue();
        assertThat(contiene(datos, 0x1B, 0x74, 0x02)).isTrue();
    }

    @Test
    void abrirCajonManda_ESC_p_0_25_250() {
        byte[] datos = new EscPos().abrirCajon().bytes();

        assertThat(datos).containsExactly(0x1B, 0x70, 0x00, 0x19, (byte) 0xFA);
    }

    @Test
    void cortarManda_GS_V_66() {
        assertThat(contiene(new EscPos().cortar().bytes(), 0x1D, 0x56, 0x42)).isTrue();
    }

    @Test
    void laEnieYLasTildesSalenEnPc850() {
        byte[] datos = new EscPos().linea("ñÑáéíóú").bytes();

        assertThat(datos).startsWith(0xA4, 0xA5, 0xA0, 0x82, 0xA1, 0xA2, 0xA3);
        assertThat(datos[datos.length - 1]).isEqualTo((byte) 0x0A);
    }

    @Test
    void guardaElTextoPlanoParaVerloSinImpresora() {
        EscPos p = new EscPos().inicializar().linea("Hola").avanzar(2).linea("Chao");

        assertThat(p.textoPlano()).isEqualTo("Hola\n\n\nChao\n");
    }
}
