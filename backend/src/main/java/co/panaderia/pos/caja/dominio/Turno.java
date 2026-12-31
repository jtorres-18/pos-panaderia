package co.panaderia.pos.caja.dominio;

import co.panaderia.pos.compartido.dominio.ReglaDeNegocioException;
import co.panaderia.pos.compartido.dominio.Texto;
import java.time.Instant;
import java.util.UUID;

/**
 * Un turno de caja: desde que alguien la abre con una base de efectivo hasta que la cierra contando el cajón.
 * Mientras está abierto, efectivoContado, efectivoEsperado y cerradoEn son null.
 */
public record Turno(
        UUID id,
        String cajero,
        long baseInicial,
        Instant abiertoEn,
        Instant cerradoEn,
        Long efectivoContado,
        Long efectivoEsperado,
        EstadoTurno estado) {

    public static Turno abrir(String cajero, long baseInicial, Instant ahora) {
        String nombre = Texto.obligatorio(cajero, "el nombre del cajero", 80);
        if (baseInicial < 0) {
            throw new ReglaDeNegocioException("La base de la caja no puede ser negativa");
        }
        return new Turno(UUID.randomUUID(), nombre, baseInicial, ahora, null, null, null, EstadoTurno.ABIERTO);
    }

    /**
     * Cierra el turno. Lo que debería haber en el cajón es la base más lo que entró en efectivo.
     * Las transferencias no pasan por el cajón, por eso no se cuentan aquí.
     */
    public Turno cerrar(long efectivoContado, long ventasEnEfectivo, Instant ahora) {
        if (estado != EstadoTurno.ABIERTO) {
            throw new ReglaDeNegocioException("Esta caja ya está cerrada");
        }
        if (efectivoContado < 0) {
            throw new ReglaDeNegocioException("El efectivo contado no puede ser negativo");
        }
        long esperado = baseInicial + ventasEnEfectivo;
        return new Turno(id, cajero, baseInicial, abiertoEn, ahora, efectivoContado, esperado, EstadoTurno.CERRADO);
    }

    /** Positivo si sobra plata en el cajón, negativo si falta. */
    public long diferencia() {
        if (estado != EstadoTurno.CERRADO) {
            throw new IllegalStateException("El turno sigue abierto");
        }
        return efectivoContado - efectivoEsperado;
    }
}
