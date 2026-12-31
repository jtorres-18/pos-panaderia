# Backend

API del POS: Java 21, Spring Boot 3 reactivo (WebFlux + R2DBC), PostgreSQL con Flyway.

## Módulos (`co.panaderia.pos`)

| Módulo | Qué hace |
|---|---|
| `caja` | Abrir y cerrar turno con arqueo |
| `ventas` | Registrar una venta en efectivo o por transferencia |
| `catalogo` | Productos con precio y categoría |
| `impresion` | Tirilla ESC/POS, impresora por red (TCP 9100) y virtual |
| `compartido` | Reglas y utilidades comunes (dinero en pesos enteros) |

Cada módulo tiene `dominio` (Java puro), `aplicacion` (casos de uso y puertos) e `infraestructura` (adaptadores).
`ArquitecturaTest` verifica que las dependencias solo apunten hacia adentro.

## API

| Método y ruta | Qué hace |
|---|---|
| `GET /api/caja/actual` | 200 con el turno abierto, o 204 si la caja está cerrada |
| `POST /api/caja/abrir` | `{cajero, baseInicial}` |
| `POST /api/caja/cerrar` | `{efectivoContado}`: calcula el cuadre e imprime el cierre |
| `POST /api/ventas` | `{lineas:[{descripcion,cantidad,precioUnitario}], medioDePago, recibido}`: guarda e imprime |
| `GET /api/productos` · `POST /api/productos` | Catálogo |

Los errores de negocio responden 422 con `{"mensaje": "..."}`.

## Comandos

```bash
mvn verify                # compila y corre todas las pruebas
mvn spring-boot:run       # necesita POSTGRES_PASSWORD (y la base de datos, ver docker-compose.yml)
```

Con `SPRING_PROFILES_ACTIVE=demo` se cargan productos inventados si la base está vacía.
