package co.panaderia.pos.caja.infraestructura;

import co.panaderia.pos.caja.aplicacion.AbrirTurno;
import co.panaderia.pos.caja.aplicacion.CerrarTurno;
import co.panaderia.pos.caja.aplicacion.ConsultarTurnoActual;
import co.panaderia.pos.caja.aplicacion.ImpresionDeCierre;
import co.panaderia.pos.caja.aplicacion.TotalesDeVentas;
import co.panaderia.pos.caja.aplicacion.TurnoRepositorio;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ConfiguracionCaja {

    @Bean
    AbrirTurno abrirTurno(TurnoRepositorio turnos, Clock reloj) {
        return new AbrirTurno(turnos, reloj);
    }

    @Bean
    ConsultarTurnoActual consultarTurnoActual(TurnoRepositorio turnos) {
        return new ConsultarTurnoActual(turnos);
    }

    @Bean
    CerrarTurno cerrarTurno(TurnoRepositorio turnos, TotalesDeVentas totales, ImpresionDeCierre impresion, Clock reloj) {
        return new CerrarTurno(turnos, totales, impresion, reloj);
    }
}
