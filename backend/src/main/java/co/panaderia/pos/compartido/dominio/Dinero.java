package co.panaderia.pos.compartido.dominio;

import java.util.Locale;

/** El dinero se maneja en pesos enteros (long): la panadería no usa centavos. */
public final class Dinero {

    private Dinero() {
    }

    /** 7500 -> "$7.500" */
    public static String formatear(long pesos) {
        String signo = pesos < 0 ? "-" : "";
        String numero = String.format(Locale.ROOT, "%,d", Math.abs(pesos)).replace(',', '.');
        return signo + "$" + numero;
    }
}
