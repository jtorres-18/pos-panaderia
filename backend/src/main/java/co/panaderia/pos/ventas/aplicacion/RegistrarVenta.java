package co.panaderia.pos.ventas.aplicacion;

import co.panaderia.pos.compartido.dominio.ReglaDeNegocioException;
import co.panaderia.pos.ventas.dominio.LineaDeVenta;
import co.panaderia.pos.ventas.dominio.MedioDePago;
import co.panaderia.pos.ventas.dominio.Venta;
import java.time.Clock;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

public class RegistrarVenta {

    private static final Logger log = LoggerFactory.getLogger(RegistrarVenta.class);

    private final CajaAbierta caja;
    private final VentaRepositorio ventas;
    private final ImpresionDeVenta impresion;
    private final Clock reloj;

    public RegistrarVenta(CajaAbierta caja, VentaRepositorio ventas, ImpresionDeVenta impresion, Clock reloj) {
        this.caja = caja;
        this.ventas = ventas;
        this.impresion = impresion;
        this.reloj = reloj;
    }

    public Mono<ResultadoDeVenta> ejecutar(List<LineaDeVenta> lineas, MedioDePago medioDePago, long recibido) {
        return caja.turnoActual()
                .switchIfEmpty(Mono.error(new ReglaDeNegocioException("Abre la caja antes de vender")))
                .map(turno -> Venta.nueva(turno.id(), turno.cajero(), lineas, medioDePago, recibido, reloj.instant()))
                .flatMap(ventas::guardar)
                // Primero se guarda y después se imprime: si la impresora falla, la venta no se pierde.
                .flatMap(venta -> impresion.imprimir(venta, venta.medioDePago() == MedioDePago.EFECTIVO)
                        .thenReturn(true)
                        .onErrorResume(error -> {
                            log.error("No se pudo imprimir la tirilla de la venta {}", venta.numero(), error);
                            return Mono.just(false);
                        })
                        .map(impresa -> new ResultadoDeVenta(venta, impresa)));
    }
}
