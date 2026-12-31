package co.panaderia.pos.ventas.dominio;

import co.panaderia.pos.compartido.dominio.ReglaDeNegocioException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Una venta ya cobrada. Una venta equivocada no se borra: se anula (ADR 010).
 * numero es el consecutivo que asigna la base de datos; vale 0 mientras la venta no se haya guardado.
 */
public record Venta(
        UUID id,
        long numero,
        UUID turnoId,
        String cajero,
        Instant fecha,
        List<LineaDeVenta> lineas,
        MedioDePago medioDePago,
        long recibido,
        long total,
        long vueltas,
        EstadoDeVenta estado) {

    public Venta {
        lineas = List.copyOf(lineas);
    }

    /**
     * Efectivo: el cliente entrega al menos el total y se devuelven las vueltas.
     * Transferencia: se paga exacto, así que lo recibido es el total y no hay vueltas.
     */
    public static Venta nueva(UUID turnoId, String cajero, List<LineaDeVenta> lineas,
                              MedioDePago medioDePago, long recibido, Instant ahora) {
        if (lineas == null || lineas.isEmpty()) {
            throw new ReglaDeNegocioException("Agrega al menos un producto a la venta");
        }
        if (medioDePago == null) {
            throw new ReglaDeNegocioException("Elige cómo paga el cliente");
        }
        long total = lineas.stream().mapToLong(LineaDeVenta::subtotal).sum();
        long recibidoFinal;
        long vueltas;
        if (medioDePago == MedioDePago.EFECTIVO) {
            if (recibido < total) {
                throw new ReglaDeNegocioException("El efectivo recibido no alcanza para pagar el total");
            }
            recibidoFinal = recibido;
            vueltas = recibido - total;
        } else {
            recibidoFinal = total;
            vueltas = 0;
        }
        return new Venta(UUID.randomUUID(), 0, turnoId, cajero, ahora, lineas, medioDePago,
                recibidoFinal, total, vueltas, EstadoDeVenta.COMPLETADA);
    }

    public Venta conNumero(long nuevoNumero) {
        return new Venta(id, nuevoNumero, turnoId, cajero, fecha, lineas, medioDePago,
                recibido, total, vueltas, estado);
    }
}
