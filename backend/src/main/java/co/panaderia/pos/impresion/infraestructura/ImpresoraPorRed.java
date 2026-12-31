package co.panaderia.pos.impresion.infraestructura;

import co.panaderia.pos.impresion.aplicacion.Impresion;
import co.panaderia.pos.impresion.aplicacion.Impresora;
import io.netty.channel.ChannelOption;
import java.time.Duration;
import reactor.core.publisher.Mono;
import reactor.netty.tcp.TcpClient;

/** Manda los bytes ESC/POS por TCP al puerto 9100 de la impresora, sin bloquear el hilo reactivo (ADR 006). */
public class ImpresoraPorRed implements Impresora {

    private final String host;
    private final int puerto;

    public ImpresoraPorRed(String host, int puerto) {
        this.host = host;
        this.puerto = puerto;
    }

    @Override
    public Mono<Void> enviar(Impresion impresion) {
        return TcpClient.create()
                .host(host)
                .port(puerto)
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 3000)
                .connect()
                .flatMap(conexion -> conexion.outbound()
                        .sendByteArray(Mono.just(impresion.datos()))
                        .then()
                        .timeout(Duration.ofSeconds(5))
                        .doFinally(senal -> conexion.dispose()));
    }
}
