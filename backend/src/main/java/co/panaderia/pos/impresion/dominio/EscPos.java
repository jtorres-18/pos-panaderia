package co.panaderia.pos.impresion.dominio;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;

/**
 * Constructor de comandos ESC/POS para impresoras térmicas de 80 mm.
 * Además de los bytes, guarda el texto plano para poder verlo sin impresora (impresora virtual, pruebas).
 */
public final class EscPos {

    /** Tabla de caracteres PC850: trae tildes y ñ. Se confirma con la hoja de prueba de la impresora. */
    public static final Charset PC850 = Charset.forName("IBM850");

    public enum Alineacion {
        IZQUIERDA(0), CENTRO(1), DERECHA(2);

        private final int codigo;

        Alineacion(int codigo) {
            this.codigo = codigo;
        }
    }

    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    private final StringBuilder texto = new StringBuilder();

    /** ESC @ (reiniciar) y ESC t 2 (tabla de caracteres PC850). */
    public EscPos inicializar() {
        bytes.writeBytes(new byte[] {0x1B, 0x40, 0x1B, 0x74, 0x02});
        return this;
    }

    /** ESC a n */
    public EscPos alinear(Alineacion alineacion) {
        bytes.writeBytes(new byte[] {0x1B, 0x61, (byte) alineacion.codigo});
        return this;
    }

    /** ESC E n */
    public EscPos negrita(boolean activa) {
        bytes.writeBytes(new byte[] {0x1B, 0x45, (byte) (activa ? 1 : 0)});
        return this;
    }

    /** GS ! n: doble ancho y doble alto. */
    public EscPos letraGrande(boolean activa) {
        bytes.writeBytes(new byte[] {0x1D, 0x21, (byte) (activa ? 0x11 : 0x00)});
        return this;
    }

    public EscPos linea(String linea) {
        bytes.writeBytes(linea.getBytes(PC850));
        bytes.write(0x0A);
        texto.append(linea).append('\n');
        return this;
    }

    public EscPos lineaEnBlanco() {
        return linea("");
    }

    /** ESC d n: avanza n líneas el papel. */
    public EscPos avanzar(int lineas) {
        bytes.writeBytes(new byte[] {0x1B, 0x64, (byte) lineas});
        texto.append("\n".repeat(lineas));
        return this;
    }

    /** GS V 66 n: avanza un poco y hace corte parcial. */
    public EscPos cortar() {
        bytes.writeBytes(new byte[] {0x1D, 0x56, 0x42, 0x03});
        return this;
    }

    /** ESC p 0 25 250: pulso al cajón monedero conectado a la impresora. */
    public EscPos abrirCajon() {
        bytes.writeBytes(new byte[] {0x1B, 0x70, 0x00, 0x19, (byte) 0xFA});
        return this;
    }

    public byte[] bytes() {
        return bytes.toByteArray();
    }

    public String textoPlano() {
        return texto.toString();
    }
}
