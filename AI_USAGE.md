# AI Usage

## Prompts usados

- Solicitud de inspección completa del workspace y ajuste a la Actividad 3.
- Solicitud de implementar autenticación phantom token, Gateway autenticador, asincronía, WebSocket, Docker y documentación.

## Cambios generados con IA

- Creación de `users-service`.
- Creación de `comms-service`.
- Refuerzo de `gateway`.
- Refuerzo de `orders-service`.
- Seguridad de `catalogue-service`.
- Integración real del frontend con autenticación y WebSocket.
- Nuevo `docker-compose.yml`, `.env.example`, `sql/*.sql` y `README.md`.

## Estimaciones

- Respuestas correctas o útiles con ajustes menores: `80%`
- Respuestas parcialmente correctas: `15%`
- Respuestas incorrectas o que requirieron corrección: `5%`
- Líneas aproximadas generadas con IA: `2200-2800`
- Tiempo ahorrado estimado: `8-12 horas`

## Observaciones

- Fue necesario validar localmente compilación Maven y lint/build del frontend.
- Fue necesario corregir detalles mecánicos de imports, lint de React y entorno de Node activo.
- No se implementó Elasticsearch en esta iteración porque se priorizaron los requisitos obligatorios de autenticación, asincronía y despliegue.
