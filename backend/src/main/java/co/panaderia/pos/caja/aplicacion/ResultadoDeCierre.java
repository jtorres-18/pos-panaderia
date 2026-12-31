package co.panaderia.pos.caja.aplicacion;

/** impreso = false cuando la impresora falló: el cierre igual quedó guardado. */
public record ResultadoDeCierre(ResumenDeCierre resumen, boolean impreso) {
}
