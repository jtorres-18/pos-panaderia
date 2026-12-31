package co.panaderia.pos.impresion.aplicacion;

import co.panaderia.pos.ventas.aplicacion.ImpresionDeVenta;
import co.panaderia.pos.ventas.dominio.Venta;
import reactor.core.publisher.Mono;

public class ImprimirTirillaDeVenta implements ImpresionDeVenta {

    private final Tirillas tirillas;
    private final Impresora impresora;

    public ImprimirTirillaDeVenta(Tirillas tirillas, Impresora impresora) {
        this.tirillas = tirillas;
        this.impresora = impresora;
    }

    @Override
    public Mono<Void> imprimir(Venta venta, boolean abrirCajon) {
        return Mono.defer(() -> impresora.enviar(tirillas.deVenta(venta, abrirCajon)));
    }
}
