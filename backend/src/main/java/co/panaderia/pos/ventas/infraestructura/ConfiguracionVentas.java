package co.panaderia.pos.ventas.infraestructura;

import co.panaderia.pos.ventas.aplicacion.CajaAbierta;
import co.panaderia.pos.ventas.aplicacion.ImpresionDeVenta;
import co.panaderia.pos.ventas.aplicacion.RegistrarVenta;
import co.panaderia.pos.ventas.aplicacion.VentaRepositorio;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ConfiguracionVentas {

    @Bean
    RegistrarVenta registrarVenta(CajaAbierta caja, VentaRepositorio ventas, ImpresionDeVenta impresion, Clock reloj) {
        return new RegistrarVenta(caja, ventas, impresion, reloj);
    }
}
