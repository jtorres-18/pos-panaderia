package co.panaderia.pos.compartido.dominio;

public final class Texto {

    private Texto() {
    }

    /** Valida que haya texto y lo devuelve sin espacios sobrantes. */
    public static String obligatorio(String valor, String nombreDelCampo, int maximo) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaDeNegocioException("Falta " + nombreDelCampo);
        }
        String limpio = valor.strip();
        if (limpio.length() > maximo) {
            throw new ReglaDeNegocioException(nombreDelCampo + " es muy largo (máximo " + maximo + " letras)");
        }
        return limpio;
    }
}
