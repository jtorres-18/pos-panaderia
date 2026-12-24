# Cómo trabajamos

## Regla número uno: el repo es público

Nunca subas datos reales de la panadería: ventas, nombres de clientes o cajeros, teléfonos, IPs, claves ni respaldos. Eso aplica al código, los commits, los issues, los PR y las capturas.

- Las claves van en `.env`, que no se sube. Solo `.env.example` va al repo, con valores de ejemplo.
- Los datos de prueba se inventan.
- El CI revisa cada PR con Gitleaks. Si se sube una clave por error, no basta con borrarla en otro commit: hay que cambiarla.

## Flujo

1. **Historia en el tablero.** Cada tarea es un issue (plantilla *Historia de usuario* o *Error*), con story points, sprint y prioridad en GitHub Projects.
2. **Rama desde `main`**, con el número del issue:
   - `feat/12-cobro-efectivo`
   - `fix/31-vueltas-negativas`
   - `docs/5-adr-impresion`
3. **Commits pequeños** con [Conventional Commits](https://www.conventionalcommits.org/es/v1.0.0/):
   - `feat(ventas): calcular vueltas al cobrar en efectivo`
   - `fix(caja): no permitir cerrar turno con ventas abiertas`
   - `test(ventas): casos de pago insuficiente`
   - Tipos: `feat`, `fix`, `test`, `refactor`, `docs`, `ci`, `build`, `chore`.
4. **Pull request** a `main` con `Closes #12` en la descripción, para que el issue se cierre solo al fusionar.
5. **Revisión.** El CI debe quedar en verde y el dueño del repo aprueba (CODEOWNERS). Se fusiona con *Squash and merge* y se borra la rama.

## Estados del tablero

Backlog → Por hacer → En progreso → En revisión → Hecho

## Arquitectura en dos reglas

- El `dominio` no importa nada de Spring, R2DBC ni de otros módulos de infraestructura.
- Un módulo solo usa otro a través de sus puertos (interfaces en `aplicacion`). ArchUnit lo verifica.

Las decisiones de arquitectura están en [`docs/adr/`](docs/adr/). Si cambias una, escribe una ADR nueva que reemplace la anterior.
