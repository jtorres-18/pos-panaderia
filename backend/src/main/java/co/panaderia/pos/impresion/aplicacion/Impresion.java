package co.panaderia.pos.impresion.aplicacion;

/** Lo que se le manda a la impresora: los bytes ESC/POS y el mismo contenido como texto legible. */
public record Impresion(byte[] datos, String texto) {
}
