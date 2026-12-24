# ADR 015: Costo cero por ahora

- **Estado:** Aceptada
- **Fecha:** 2026-12-08

## Contexto

El proyecto no debe generar costos mensuales mientras se construye y se valida en la panadería.

## Decisión

Todo corre local. Se usan solo servicios gratis: GitHub (Actions, Container Registry, Projects y Environments, gratis en repos públicos), SonarQube Cloud (gratis para proyectos públicos), Docker Desktop (gratis para negocios pequeños), Healthchecks.io y Telegram para avisos, y disco USB más Google Drive para respaldos. AWS, Terraform, la API central y el consumo del outbox se posponen.

## Alternativas descartadas

- Nube desde ya: una EC2 de QA cuesta unos US$7 a 10 al mes, y ECS con balanceador y RDS pasa de US$40 por ambiente.

## Consecuencias

- El repo debe ser público para que estos servicios sean gratis, así que nunca se suben datos reales ni claves.
- Las ADR 007 y 009 quedan aceptadas pero pospuestas.
