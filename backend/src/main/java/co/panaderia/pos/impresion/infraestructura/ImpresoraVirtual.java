package co.panaderia.pos.impresion.infraestructura;

import co.panaderia.pos.impresion.aplicacion.Impresion;
import co.panaderia.pos.impresion.aplicacion.Impresora;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/** Para desarrollo y QA: no imprime, deja la tirilla como texto en el log y en una carpeta. */
public class ImpresoraVirtual implements Impresora {

    private static final Logger log = LoggerFactory.getLogger(ImpresoraVirtual.class);
    private static final DateTimeFormatter MARCA = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private final Path carpeta;

    public ImpresoraVirtual(Path carpeta) {
        this.carpeta = carpeta;
    }

    @Override
    public Mono<Void> enviar(Impresion impresion) {
        return Mono.<Void>fromRunnable(() -> {
            try {
                Files.createDirectories(carpeta);
                Path archivo = carpeta.resolve("tirilla-" + LocalDateTime.now().format(MARCA) + ".txt");
                Files.writeString(archivo, impresion.texto(), StandardCharsets.UTF_8);
                log.info("[impresora virtual] {}\n{}", archivo, impresion.texto());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }).subscribeOn(Schedulers.boundedElastic());
    }
}
