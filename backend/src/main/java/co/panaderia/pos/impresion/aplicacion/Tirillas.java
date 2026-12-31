package co.panaderia.pos.impresion.aplicacion;

import co.panaderia.pos.caja.aplicacion.ResumenDeCierre;
import co.panaderia.pos.caja.dominio.Turno;
import co.panaderia.pos.compartido.dominio.Dinero;
import co.panaderia.pos.compartido.dominio.Zona;
import co.panaderia.pos.impresion.dominio.EscPos;
import co.panaderia.pos.impresion.dominio.EscPos.Alineacion;
import co.panaderia.pos.ventas.dominio.LineaDeVenta;
import co.panaderia.pos.ventas.dominio.MedioDePago;
import co.panaderia.pos.ventas.dominio.Venta;
import java.time.Instant;
import java.time.format.DateTimeFormatter;

/** Arma el contenido de las tirillas: la de venta y la de cierre de caja. */
public class Tirillas {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(Zona.BOGOTA);

    private final DatosDelNegocio negocio;
    private final int columnas;

    public Tirillas(DatosDelNegocio negocio, int columnas) {
        this.negocio = negocio;
        this.columnas = columnas;
    }

    public Impresion deVenta(Venta venta, boolean abrirCajon) {
        EscPos p = new EscPos().inicializar();
        if (abrirCajon) {
            p.abrirCajon();
        }
        encabezado(p);
        p.linea(separador());
        p.linea(izquierdaYDerecha("Venta #" + String.format("%06d", venta.numero()), fecha(venta.fecha())));
        p.linea("Atendió: " + venta.cajero());
        p.linea(separador());
        for (LineaDeVenta linea : venta.lineas()) {
            p.linea(izquierdaYDerecha(linea.cantidad() + " x " + linea.descripcion(), Dinero.formatear(linea.subtotal())));
        }
        p.linea(separador());
        p.negrita(true).linea(izquierdaYDerecha("TOTAL", Dinero.formatear(venta.total()))).negrita(false);
        if (venta.medioDePago() == MedioDePago.EFECTIVO) {
            p.linea(izquierdaYDerecha("Efectivo", Dinero.formatear(venta.recibido())));
            p.linea(izquierdaYDerecha("Vueltas", Dinero.formatear(venta.vueltas())));
        } else {
            p.linea(izquierdaYDerecha("Transferencia", Dinero.formatear(venta.total())));
        }
        p.linea(separador());
        pie(p);
        return new Impresion(p.bytes(), p.textoPlano());
    }

    public Impresion deCierre(ResumenDeCierre resumen) {
        Turno turno = resumen.turno();
        var totales = resumen.totales();
        EscPos p = new EscPos().inicializar();
        encabezado(p);
        p.linea(separador());
        p.alinear(Alineacion.CENTRO).negrita(true).linea("CIERRE DE CAJA").negrita(false).alinear(Alineacion.IZQUIERDA);
        p.linea("Cajero: " + turno.cajero());
        p.linea(izquierdaYDerecha("Abierta", fecha(turno.abiertoEn())));
        p.linea(izquierdaYDerecha("Cerrada", fecha(turno.cerradoEn())));
        p.linea(separador());
        p.linea(izquierdaYDerecha("Ventas realizadas", String.valueOf(totales.cantidadDeVentas())));
        p.linea(izquierdaYDerecha("Ventas en efectivo", Dinero.formatear(totales.efectivo())));
        p.linea(izquierdaYDerecha("Ventas por transferencia", Dinero.formatear(totales.transferencias())));
        p.linea(izquierdaYDerecha("Total vendido", Dinero.formatear(totales.total())));
        p.linea(separador());
        p.linea(izquierdaYDerecha("Base inicial", Dinero.formatear(turno.baseInicial())));
        p.linea(izquierdaYDerecha("Efectivo esperado", Dinero.formatear(turno.efectivoEsperado())));
        p.linea(izquierdaYDerecha("Efectivo contado", Dinero.formatear(turno.efectivoContado())));
        long diferencia = turno.diferencia();
        String etiqueta = diferencia == 0 ? "Cuadra" : (diferencia > 0 ? "Sobra" : "Falta");
        p.negrita(true).linea(izquierdaYDerecha(etiqueta, Dinero.formatear(Math.abs(diferencia)))).negrita(false);
        p.linea(separador());
        p.avanzar(3).cortar();
        return new Impresion(p.bytes(), p.textoPlano());
    }

    private void encabezado(EscPos p) {
        p.alinear(Alineacion.CENTRO);
        p.negrita(true).linea(negocio.nombre()).negrita(false);
        lineaSiHay(p, negocio.nit() == null || negocio.nit().isBlank() ? "" : "NIT " + negocio.nit());
        lineaSiHay(p, negocio.direccion());
        lineaSiHay(p, negocio.telefono() == null || negocio.telefono().isBlank() ? "" : "Tel. " + negocio.telefono());
        lineaSiHay(p, negocio.leyenda());
        p.alinear(Alineacion.IZQUIERDA);
    }

    private void pie(EscPos p) {
        p.alinear(Alineacion.CENTRO);
        lineaSiHay(p, negocio.mensajeFinal());
        p.alinear(Alineacion.IZQUIERDA);
        p.avanzar(3).cortar();
    }

    private void lineaSiHay(EscPos p, String texto) {
        if (texto != null && !texto.isBlank()) {
            p.linea(texto);
        }
    }

    private String separador() {
        return "-".repeat(columnas);
    }

    private String fecha(Instant instante) {
        return FECHA.format(instante);
    }

    /** Texto a la izquierda y valor a la derecha, ocupando todo el ancho. Si no cabe, recorta el texto. */
    String izquierdaYDerecha(String izquierda, String derecha) {
        int espacioParaTexto = columnas - derecha.length() - 1;
        String texto = izquierda.length() > espacioParaTexto
                ? izquierda.substring(0, Math.max(espacioParaTexto, 0))
                : izquierda;
        return texto + " ".repeat(columnas - texto.length() - derecha.length()) + derecha;
    }
}
