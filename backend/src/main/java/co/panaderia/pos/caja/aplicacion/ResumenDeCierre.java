package co.panaderia.pos.caja.aplicacion;

import co.panaderia.pos.caja.dominio.Turno;

public record ResumenDeCierre(Turno turno, TotalesDeVentas.Totales totales) {
}
