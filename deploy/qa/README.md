# Ambiente de QA

Corre en el PC de desarrollo como un proyecto Compose aparte (`docker compose -p pos-qa`),
en otros puertos (por ejemplo 8081 y 5433), con su propio volumen y datos inventados.
Usa la impresora virtual en lugar de la real y muestra el aviso "AMBIENTE QA".

Pendiente: `docker-compose.qa.yml`, `qa.ps1 <sha>` y los datos de prueba.
