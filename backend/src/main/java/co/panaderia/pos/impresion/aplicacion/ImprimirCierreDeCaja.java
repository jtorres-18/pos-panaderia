package co.panaderia.pos.impresion.aplicacion;

import co.panaderia.pos.caja.aplicacion.ImpresionDeCierre;
import co.panaderia.pos.caja.aplicacion.ResumenDeCierre;
import reactor.core.publisher.Mono;

public class ImprimirCierreDeCaja implements ImpresionDeCierre {

    private final Tirillas tirillas;
    private final Impresora impresora;

    public ImprimirCierreDeCaja(Tirillas tirillas, Impresora impresora) {
        this.tirillas = tirillas;
        this.impresora = impresora;
    }

    @Override
    public Mono<Void> imprimir(ResumenDeCierre resumen) {
        return Mono.defer(() -> impresora.enviar(tirillas.deCierre(resumen)));
    }
}
