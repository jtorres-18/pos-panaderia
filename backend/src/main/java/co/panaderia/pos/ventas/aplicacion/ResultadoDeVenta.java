package co.panaderia.pos.ventas.aplicacion;

import co.panaderia.pos.ventas.dominio.Venta;

/** impresa = false cuando la impresora falló: la venta igual quedó guardada. */
public record ResultadoDeVenta(Venta venta, boolean impresa) {
}
