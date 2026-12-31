package co.panaderia.pos.ventas.dominio;

import co.panaderia.pos.compartido.dominio.ReglaDeNegocioException;
import co.panaderia.pos.compartido.dominio.Texto;

public record LineaDeVenta(String descripcion, int cantidad, long precioUnitario) {

    public LineaDeVenta {
        descripcion = Texto.obligatorio(descripcion, "la descripción del producto", 120);
        if (cantidad <= 0) {
            throw new ReglaDeNegocioException("La cantidad de " + descripcion + " debe ser mayor a cero");
        }
        if (precioUnitario < 0) {
            throw new ReglaDeNegocioException("El precio de " + descripcion + " no puede ser negativo");
        }
    }

    public long subtotal() {
        return cantidad * precioUnitario;
    }
}
