# Automatizacion de pruebas - Actividad 3

## 1. Sistema bajo prueba

- Frontend: `relatos-de-papel`, React 19 + Vite.
- Backend: `backend-relatos`, microservicios Spring Boot 3.2.4 con Gateway, Eureka, PostgreSQL, Redis y RabbitMQ.
- Dominio usado en las pruebas: catalogo de libros (`books`) y flujo de compra de `Relatos de Papel`.

## 2. Herramientas utilizadas

- Playwright Test para pruebas API REST.
- Cucumber + Playwright para pruebas BDD/UI.
- k6 para carga y rendimiento.
- OWASP ZAP via Docker para seguridad.

## 3. Instalacion de dependencias

Desde la raiz del repositorio:

```bash
cp .env.test.example .env.test
npm install
npm run test:install:browsers
```

Para el sistema bajo prueba:

```bash
cp .env.example .env
cp relatos-de-papel/.env.example relatos-de-papel/.env
docker compose up --build
```

## 4. Configuracion de `.env.test`

Variables principales:

- `API_URL=http://localhost:8080/api`
- `WEB_URL=http://localhost:5173`
- `OPENAPI_URL=http://localhost:8080/api-json`
- `TEST_USER` y `TEST_PASSWORD`: cuenta cliente para BDD.
- `ADMIN_EMAIL` y `ADMIN_PASSWORD`: cuenta con permisos para CRUD de catalogo.
- `TEST_PRODUCT_SKU`: identificador repetible para el libro de prueba del CRUD.
- `TEST_PRODUCT_TITLE`: libro semilla usado en BDD y carga.
- `K6_VUS`, `K6_DURATION`, `K6_SLEEP`: parametrizacion de carga.

## 5. Como ejecutar pruebas API

```bash
npm run test:api
```

Cobertura implementada:

- Limpieza inicial por ISBN.
- Validacion de inexistencia previa.
- Creacion de libro.
- Consulta por ID.
- Validacion de codigo HTTP, estructura JSON y valores.
- Actualizacion parcial con `PATCH`.
- Verificacion de persistencia.
- Validacion de ocultamiento en busqueda publica.
- Eliminacion final y comprobacion `404`.
- Limpieza final idempotente.

Evidencias:

- `evidencias/api/playwright-report/`
- `evidencias/api/results/book-crud-summary.json`
- `evidencias/api/results/book-crud-summary.md`

## 6. Como ejecutar pruebas BDD/UI

```bash
npm run test:bdd
```

Escenario implementado:

- Login con usuario cliente.
- Busqueda de libro real.
- Seleccion desde resultados.
- Adicion al carrito.
- Checkout.
- Confirmacion de compra.
- Validacion de mensaje final y visibilidad del pedido en perfil.

Evidencias:

- `evidencias/bdd/cucumber-report.json`
- `evidencias/bdd/html/`
- `evidencias/capturas/`
- `evidencias/videos/`

## 7. Como ejecutar pruebas de carga

Ejecucion local pequena:

```bash
npm run test:load
```

Ejemplos parametrizados:

```bash
K6_VUS=50 K6_DURATION=30s npm run test:load
K6_VUS=500 K6_DURATION=2m npm run test:load
K6_VUS=1000 K6_DURATION=5m npm run test:load
```

Ejecucion distribuida sugerida para 10.000 usuarios:

1. Preparar 4 maquinas con la misma version de k6 y el mismo `.env.test`.
2. Ejecutar en cada maquina `K6_VUS=2500 K6_DURATION=5m npm run test:load`.
3. Lanzar todas las maquinas contra el mismo `API_URL` dentro de la misma ventana temporal.
4. Consolidar los archivos `evidencias/load/buscar-productos-summary.*`.

Thresholds configurados:

- `http_req_duration: avg < 2000`
- `http_req_failed: rate < 0.01`

Evidencias:

- `evidencias/load/buscar-productos-summary.json`
- `evidencias/load/buscar-productos-summary.md`

## 8. Como ejecutar pruebas de seguridad

Frontend:

```bash
npm run test:security:web
```

API:

```bash
npm run test:security:api
```

Comportamiento del escaneo API:

- Si `OPENAPI_URL` responde, se usa `zap-api-scan.py`.
- Si no existe OpenAPI accesible, se hace fallback a `zap-baseline.py` contra `API_URL` y se deja nota en evidencia.

Evidencias:

- `evidencias/security/zap-web-report.html`
- `evidencias/security/zap-web-report.json`
- `evidencias/security/zap-web-summary.md`
- `evidencias/security/zap-api-report.html`
- `evidencias/security/zap-api-report.json`
- `evidencias/security/zap-api-summary.md`

## 9. Donde quedan los reportes

- API: `evidencias/api/`
- BDD: `evidencias/bdd/`
- Capturas: `evidencias/capturas/`
- Videos: `evidencias/videos/`
- Carga: `evidencias/load/`
- Seguridad: `evidencias/security/`

## 10. Evidencias sugeridas para el ZIP final

- Reporte HTML de Playwright API.
- Reporte HTML de Cucumber.
- Captura y video del flujo BDD.
- Resumen Markdown y JSON de k6.
- Reportes HTML/JSON/Markdown de ZAP.
- Este `tests/README.md`.

## 11. Como interpretar los resultados

- API: la prueba pasa solo si el CRUD completo termina con limpieza final.
- BDD: el escenario pasa si existe mensaje de compra y el pedido aparece en perfil.
- Carga: `cumple` cuando el promedio es menor a 2000 ms y la tasa de error menor a 1%.
- Seguridad: revisar clasificacion Alta, Media, Baja e Informativa del resumen Markdown generado.

## 12. Limitaciones locales

- Llegar a 10.000 usuarios desde una sola maquina local normalmente no es representativo por CPU, RAM, sockets y ancho de banda.
- Para una defensa academica es valido demostrar ejecucion local controlada y documentar el esquema distribuido.
- ZAP y k6 requieren herramientas externas instaladas (`docker` y `k6`).

## 13. Preparacion y limpieza de datos de prueba

- API CRUD: el test usa un ISBN fijo (`TEST_PRODUCT_SKU`) y antes de crear elimina cualquier libro residual con ese valor.
- BDD: reutiliza libros sembrados por `sql/init-catalogue.sql` y usuario cliente sembrado por `sql/init-users.sql`.
- El checkout genera pedidos reales; por eso la validacion busca el libro en el perfil en lugar de asumir un numero de orden fijo.

## 14. Endpoints relevantes identificados

- `POST /api/auth/token`
- `POST /api/auth/validate`
- `POST /api/auth/refresh`
- `GET /api/users/profile`
- `GET /api/catalogue/books`
- `GET /api/catalogue/books/search`
- `GET /api/catalogue/books/{id}`
- `GET /api/catalogue/books/{id}/availability`
- `POST /api/catalogue/books`
- `PUT /api/catalogue/books/{id}`
- `PATCH /api/catalogue/books/{id}`
- `DELETE /api/catalogue/books/{id}`
- `POST /api/orders`
- `GET /api/orders/me`
- `GET /api/orders/me/recent`
- `GET /api/orders/{orderId}`

## 15. Limitacion funcional encontrada

- No existe documentacion Swagger/OpenAPI en el repositorio actual; por eso el escaneo API hace fallback dinamico si `OPENAPI_URL` no esta disponible.
