package co.panaderia.pos.impresion.aplicacion;

/** Lo que va en el encabezado y el pie de la tirilla. Sale de la configuración, no del código. */
public record DatosDelNegocio(String nombre, String nit, String direccion, String telefono,
                              String mensajeFinal, String leyenda) {
}
