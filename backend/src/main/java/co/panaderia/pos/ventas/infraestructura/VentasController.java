package co.panaderia.pos.ventas.infraestructura;

import co.panaderia.pos.ventas.aplicacion.RegistrarVenta;
import co.panaderia.pos.ventas.aplicacion.ResultadoDeVenta;
import co.panaderia.pos.ventas.dominio.LineaDeVenta;
import co.panaderia.pos.ventas.dominio.MedioDePago;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/ventas")
class VentasController {

    private final RegistrarVenta registrarVenta;

    VentasController(RegistrarVenta registrarVenta) {
        this.registrarVenta = registrarVenta;
    }

    record LineaPeticion(String descripcion, int cantidad, long precioUnitario) {
    }

    record VentaPeticion(List<LineaPeticion> lineas, MedioDePago medioDePago, long recibido) {
    }

    record LineaRespuesta(String descripcion, int cantidad, long precioUnitario, long subtotal) {
    }

    record VentaRespuesta(UUID id, long numero, String cajero, Instant fecha, List<LineaRespuesta> lineas,
                          MedioDePago medioDePago, long recibido, long total, long vueltas, boolean impresa) {
        static VentaRespuesta de(ResultadoDeVenta resultado) {
            var venta = resultado.venta();
            return new VentaRespuesta(venta.id(), venta.numero(), venta.cajero(), venta.fecha(),
                    venta.lineas().stream()
                            .map(l -> new LineaRespuesta(l.descripcion(), l.cantidad(), l.precioUnitario(), l.subtotal()))
                            .toList(),
                    venta.medioDePago(), venta.recibido(), venta.total(), venta.vueltas(), resultado.impresa());
        }
    }

    @PostMapping
    Mono<VentaRespuesta> registrar(@RequestBody VentaPeticion peticion) {
        return Mono.fromSupplier(() -> lineasDe(peticion))
                .flatMap(lineas -> registrarVenta.ejecutar(lineas, peticion.medioDePago(), peticion.recibido()))
                .map(VentaRespuesta::de);
    }

    private List<LineaDeVenta> lineasDe(VentaPeticion peticion) {
        if (peticion.lineas() == null) {
            return List.of();
        }
        return peticion.lineas().stream()
                .map(l -> new LineaDeVenta(l.descripcion(), l.cantidad(), l.precioUnitario()))
                .toList();
    }
}
