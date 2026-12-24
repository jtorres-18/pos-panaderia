# ADR 011: Docker Compose en la panadería; Kubernetes solo para practicar

- **Estado:** Aceptada
- **Fecha:** 2026-12-08

## Contexto

El POS corre en un solo PC. Kubernetes es una meta de aprendizaje, pero no aporta en un solo equipo.

## Decisión

Producción usa Docker Compose en el PC de la panadería. Kubernetes se practica con k3d en el PC de desarrollo, con los manifiestos de `deploy/k8s`.

## Alternativas descartadas

- Kubernetes en el PC de la panadería: con un solo equipo no da alta disponibilidad y consume la memoria que necesita la caja.
- Instalar el .jar directo en Windows: amarra el POS a ese PC.

## Consecuencias

- El PC de la panadería necesita Docker Desktop y la virtualización activada en la BIOS.
