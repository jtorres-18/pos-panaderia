package co.panaderia.pos.catalogo.dominio;

import co.panaderia.pos.compartido.dominio.ReglaDeNegocioException;
import co.panaderia.pos.compartido.dominio.Texto;
import java.util.UUID;

public record Producto(UUID id, String nombre, long precio, String categoria, boolean activo) {

    public static Producto nuevo(String nombre, long precio, String categoria) {
        String nombreLimpio = Texto.obligatorio(nombre, "el nombre del producto", 120);
        if (precio < 0) {
            throw new ReglaDeNegocioException("El precio no puede ser negativo");
        }
        String categoriaLimpia = (categoria == null || categoria.isBlank())
                ? "General"
                : Texto.obligatorio(categoria, "la categoría", 60);
        return new Producto(UUID.randomUUID(), nombreLimpio, precio, categoriaLimpia, true);
    }
}
