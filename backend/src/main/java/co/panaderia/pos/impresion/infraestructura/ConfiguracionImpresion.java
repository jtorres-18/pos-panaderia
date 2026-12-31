package co.panaderia.pos.impresion.infraestructura;

import co.panaderia.pos.caja.aplicacion.ImpresionDeCierre;
import co.panaderia.pos.impresion.aplicacion.DatosDelNegocio;
import co.panaderia.pos.impresion.aplicacion.ImprimirCierreDeCaja;
import co.panaderia.pos.impresion.aplicacion.ImprimirTirillaDeVenta;
import co.panaderia.pos.impresion.aplicacion.Impresora;
import co.panaderia.pos.impresion.aplicacion.Tirillas;
import co.panaderia.pos.ventas.aplicacion.ImpresionDeVenta;
import java.nio.file.Path;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracionImpresion {

    @ConfigurationProperties("pos.impresora")
    public record PropiedadesDeImpresora(
            @DefaultValue("virtual") String modo,
            @DefaultValue("") String host,
            @DefaultValue("9100") int puerto,
            @DefaultValue("48") int columnas,
            @DefaultValue("impresiones") String carpetaVirtual) {
    }

    @ConfigurationProperties("pos.negocio")
    public record PropiedadesDelNegocio(
            @DefaultValue("Panadería de Ejemplo") String nombre,
            @DefaultValue("") String nit,
            @DefaultValue("") String direccion,
            @DefaultValue("") String telefono,
            @DefaultValue("¡Gracias por su compra!") String mensajeFinal,
            @DefaultValue("") String leyenda) {
    }

    @Bean
    @ConditionalOnProperty(name = "pos.impresora.modo", havingValue = "red")
    Impresora impresoraPorRed(PropiedadesDeImpresora propiedades) {
        return new ImpresoraPorRed(propiedades.host(), propiedades.puerto());
    }

    @Bean
    @ConditionalOnProperty(name = "pos.impresora.modo", havingValue = "virtual", matchIfMissing = true)
    Impresora impresoraVirtual(PropiedadesDeImpresora propiedades) {
        return new ImpresoraVirtual(Path.of(propiedades.carpetaVirtual()));
    }

    @Bean
    Tirillas tirillas(PropiedadesDelNegocio negocio, PropiedadesDeImpresora impresora) {
        return new Tirillas(new DatosDelNegocio(negocio.nombre(), negocio.nit(), negocio.direccion(),
                negocio.telefono(), negocio.mensajeFinal(), negocio.leyenda()), impresora.columnas());
    }

    @Bean
    ImpresionDeVenta impresionDeVenta(Tirillas tirillas, Impresora impresora) {
        return new ImprimirTirillaDeVenta(tirillas, impresora);
    }

    @Bean
    ImpresionDeCierre impresionDeCierre(Tirillas tirillas, Impresora impresora) {
        return new ImprimirCierreDeCaja(tirillas, impresora);
    }
}
