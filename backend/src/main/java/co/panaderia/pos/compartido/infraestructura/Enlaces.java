package co.panaderia.pos.compartido.infraestructura;

import org.springframework.r2dbc.core.DatabaseClient.GenericExecuteSpec;

public final class Enlaces {

    private Enlaces() {
    }

    /** bind() no acepta null en R2DBC: para un valor vacío hay que usar bindNull() con su tipo. */
    public static GenericExecuteSpec enlazar(GenericExecuteSpec consulta, String nombre, Object valor, Class<?> tipo) {
        return valor == null ? consulta.bindNull(nombre, tipo) : consulta.bind(nombre, valor);
    }
}
