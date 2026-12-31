package co.panaderia.pos.compartido.infraestructura;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.ReactiveTransactionManager;
import org.springframework.transaction.reactive.TransactionalOperator;

@Configuration
public class ConfiguracionBase {

    @Bean
    Clock reloj() {
        return Clock.systemUTC();
    }

    @Bean
    TransactionalOperator transaccion(ReactiveTransactionManager administrador) {
        return TransactionalOperator.create(administrador);
    }
}
