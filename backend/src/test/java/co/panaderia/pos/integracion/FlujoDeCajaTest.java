package co.panaderia.pos.integracion;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Recorre el día completo contra un PostgreSQL real: abrir caja, vender, cerrar. Se omite si no hay Docker. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@Testcontainers(disabledWithoutDocker = true)
class FlujoDeCajaTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17-alpine");

    @DynamicPropertySource
    static void propiedades(DynamicPropertyRegistry registro) {
        registro.add("spring.r2dbc.url", () -> "r2dbc:postgresql://" + POSTGRES.getHost() + ":"
                + POSTGRES.getMappedPort(PostgreSQLContainer.POSTGRESQL_PORT) + "/" + POSTGRES.getDatabaseName());
        registro.add("spring.r2dbc.username", POSTGRES::getUsername);
        registro.add("spring.r2dbc.password", POSTGRES::getPassword);
        registro.add("spring.flyway.url", POSTGRES::getJdbcUrl);
        registro.add("spring.flyway.user", POSTGRES::getUsername);
        registro.add("spring.flyway.password", POSTGRES::getPassword);
        registro.add("pos.impresora.modo", () -> "virtual");
        registro.add("pos.impresora.carpeta-virtual", () -> "target/impresiones-test");
    }

    @Autowired
    WebTestClient cliente;

    @Test
    void unDiaDeCajaCompleto() {
        // Con la caja cerrada no hay turno y no se puede vender.
        cliente.get().uri("/api/caja/actual").exchange().expectStatus().isNoContent();
        cliente.post().uri("/api/ventas")
                .bodyValue(venta("EFECTIVO", 10_000, linea("Pan de prueba", 1, 1_000)))
                .exchange().expectStatus().isEqualTo(422)
                .expectBody().jsonPath("$.mensaje").isEqualTo("Abre la caja antes de vender");

        // Se abre la caja con una base; no se puede abrir otra encima.
        cliente.post().uri("/api/caja/abrir").bodyValue(Map.of("cajero", "Cajero Prueba", "baseInicial", 50_000))
                .exchange().expectStatus().isOk()
                .expectBody().jsonPath("$.estado").isEqualTo("ABIERTO").jsonPath("$.cajero").isEqualTo("Cajero Prueba");
        cliente.post().uri("/api/caja/abrir").bodyValue(Map.of("cajero", "Otro", "baseInicial", 0))
                .exchange().expectStatus().isEqualTo(422);
        cliente.get().uri("/api/caja/actual").exchange().expectStatus().isOk();

        // Catálogo: crear, listar y rechazar un nombre repetido.
        Map<String, Object> pan = Map.of("nombre", "Pan de prueba", "precio", 1_000, "categoria", "Panes");
        cliente.post().uri("/api/productos").bodyValue(pan).exchange().expectStatus().isOk();
        cliente.post().uri("/api/productos").bodyValue(pan).exchange().expectStatus().isEqualTo(422);
        cliente.get().uri("/api/productos").exchange().expectStatus().isOk()
                .expectBody().jsonPath("$[0].nombre").isEqualTo("Pan de prueba");

        // Venta en efectivo: total 4.500, vueltas 5.500, tirilla impresa.
        cliente.post().uri("/api/ventas")
                .bodyValue(venta("EFECTIVO", 10_000, linea("Pan de prueba", 2, 1_000), linea("Café de prueba", 1, 2_500)))
                .exchange().expectStatus().isOk()
                .expectBody()
                .jsonPath("$.total").isEqualTo(4_500)
                .jsonPath("$.vueltas").isEqualTo(5_500)
                .jsonPath("$.cajero").isEqualTo("Cajero Prueba")
                .jsonPath("$.impresa").isEqualTo(true);

        // Venta por transferencia: 3.000, no entra al cajón.
        cliente.post().uri("/api/ventas")
                .bodyValue(venta("TRANSFERENCIA", 0, linea("Pastel de prueba", 1, 3_000)))
                .exchange().expectStatus().isOk()
                .expectBody().jsonPath("$.total").isEqualTo(3_000).jsonPath("$.vueltas").isEqualTo(0);

        // Cierre: debería haber 50.000 + 4.500 = 54.500 en el cajón; se cuentan 54.000, faltan 500.
        cliente.post().uri("/api/caja/cerrar").bodyValue(Map.of("efectivoContado", 54_000))
                .exchange().expectStatus().isOk()
                .expectBody()
                .jsonPath("$.cantidadDeVentas").isEqualTo(2)
                .jsonPath("$.ventasEnEfectivo").isEqualTo(4_500)
                .jsonPath("$.ventasPorTransferencia").isEqualTo(3_000)
                .jsonPath("$.efectivoEsperado").isEqualTo(54_500)
                .jsonPath("$.diferencia").isEqualTo(-500)
                .jsonPath("$.impreso").isEqualTo(true);

        // La caja quedó cerrada.
        cliente.get().uri("/api/caja/actual").exchange().expectStatus().isNoContent();
        cliente.post().uri("/api/caja/cerrar").bodyValue(Map.of("efectivoContado", 0))
                .exchange().expectStatus().isEqualTo(422);
    }

    private static Map<String, Object> linea(String descripcion, int cantidad, long precio) {
        return Map.of("descripcion", descripcion, "cantidad", cantidad, "precioUnitario", precio);
    }

    @SafeVarargs
    private static Map<String, Object> venta(String medio, long recibido, Map<String, Object>... lineas) {
        return Map.of("lineas", List.of(lineas), "medioDePago", medio, "recibido", recibido);
    }
}
