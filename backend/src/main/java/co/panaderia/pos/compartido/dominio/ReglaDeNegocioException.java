package co.panaderia.pos.compartido.dominio;

/** Se rompió una regla del negocio o el dato recibido no es válido. El mensaje se le muestra al cajero. */
public class ReglaDeNegocioException extends RuntimeException {

    public ReglaDeNegocioException(String mensaje) {
        super(mensaje);
    }
}
