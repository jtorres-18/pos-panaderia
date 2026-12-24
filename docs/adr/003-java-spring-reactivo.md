# ADR 003: Java 21 y Spring Boot 3 reactivo

- **Estado:** Aceptada
- **Fecha:** 2026-12-08

## Contexto

El volumen de la panadería no exige programación reactiva, pero practicarla es uno de los objetivos del proyecto.

## Decisión

Java 21 y Spring Boot 3 con WebFlux, Project Reactor y R2DBC de punta a punta. Los controladores son solo adaptadores HTTP de la arquitectura hexagonal (ADR 002). Las pruebas reactivas usan StepVerifier.

## Alternativas descartadas

- Spring Web MVC + JPA: más simple y suficiente para el volumen, pero no cumple el objetivo de aprender programación reactiva.

## Consecuencias

- Nada puede bloquear el hilo reactivo (ojo con la impresión, ADR 006).
- R2DBC no tiene carga perezosa ni relaciones como JPA: las consultas se escriben a mano.
