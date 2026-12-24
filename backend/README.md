# Backend

API del POS en Spring Boot 3 reactivo (WebFlux + R2DBC), con arquitectura hexagonal.

Pendiente: crear el proyecto. Paquete base `co.panaderia.pos`, un paquete por módulo
(`catalogo`, `ventas`, `caja`, `usuarios`, `encargos`, `impresion`, `avisos`, `compartido`),
cada uno con `dominio/`, `aplicacion/` e `infraestructura/`.
