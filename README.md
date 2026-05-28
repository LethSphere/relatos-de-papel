# Relatos de Papel

Arquitectura full stack para la actividad de microservicios con:

- `relatos-de-papel`: frontend en React + Vite + React Router.
- `backend-relatos/eureka-server`: registro y descubrimiento.
- `backend-relatos/gateway`: único punto de entrada del backend.
- `backend-relatos/catalogue-service`: catálogo de libros.
- `backend-relatos/orders-service`: creación e historial de órdenes.

## Arquitectura

- El frontend consume exclusivamente `http://localhost:8080`.
- El Gateway expone:
  - `GET /api/catalogue/books`
  - `GET /api/catalogue/books/search`
  - `GET /api/catalogue/books/{id}`
  - `GET /api/catalogue/books/{id}/availability`
  - `POST /api/orders`
  - `GET /api/orders/{orderId}`
  - `GET /api/orders/users/{userId}`
  - `GET /api/orders/users/{userId}/recent`
- `orders-service` valida libros llamando a `catalogue-service` mediante Eureka, sin URLs fijas.
- No se implementa autenticación real. El login del frontend sigue siendo simulado por alcance académico.

## Requisitos previos

- Java 17
- Maven 3.9+
- Node.js 20+ y npm 10+
- PostgreSQL 16+ si ejecutas sin Docker
- Docker y Docker Compose si prefieres entorno conteinerizado

## Puertos

- Eureka Server: `8761`
- API Gateway: `8080`
- Catalogue Service: `8081`
- Orders Service: `8082`
- Frontend Vite: `5173`
- PostgreSQL catalogue local: `5432`
- PostgreSQL local: `5432`

## Variables de entorno

Backend:

- `EUREKA_SERVER_URL`
- `FRONTEND_ORIGIN`
- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`

Frontend:

- `VITE_API_BASE_URL`

Hay ejemplos en [.env.example](/home/kdchaparrot/Unir/.env.example) y [relatos-de-papel/.env.example](/home/kdchaparrot/Unir/relatos-de-papel/.env.example).

## Bases de datos

Se usan dos bases separadas:

- `relatos_catalogue_db`
- `relatos_orders_db`

Scripts disponibles en [backend-relatos/sql](/home/kdchaparrot/Unir/backend-relatos/sql):

- `catalogue-ddl.sql`
- `catalogue-dml.sql`
- `orders-ddl.sql`
- `orders-dml.sql`

Creación local sugerida:

```sql
CREATE DATABASE relatos_catalogue_db;
CREATE DATABASE relatos_orders_db;
```

Ejecución de scripts con `psql`:

```bash
psql -U postgres -d relatos_catalogue_db -f backend-relatos/sql/catalogue-ddl.sql
psql -U postgres -d relatos_catalogue_db -f backend-relatos/sql/catalogue-dml.sql
psql -U postgres -d relatos_orders_db -f backend-relatos/sql/orders-ddl.sql
psql -U postgres -d relatos_orders_db -f backend-relatos/sql/orders-dml.sql
```

## Ejecución local sin Docker

1. Levanta Eureka:

```bash
cd backend-relatos
mvn -pl eureka-server spring-boot:run
```

2. Levanta Catalogue:

```bash
cd backend-relatos
DB_URL=jdbc:postgresql://localhost:5432/relatos_catalogue_db \
DB_USER=postgres \
DB_PASSWORD=postgres \
mvn -pl catalogue-service spring-boot:run
```

3. Levanta Orders:

```bash
cd backend-relatos
DB_URL=jdbc:postgresql://localhost:5432/relatos_orders_db \
DB_USER=postgres \
DB_PASSWORD=postgres \
mvn -pl orders-service spring-boot:run
```

4. Levanta Gateway:

```bash
cd backend-relatos
FRONTEND_ORIGIN=http://localhost:5173 \
mvn -pl gateway spring-boot:run
```

5. Levanta frontend:

```bash
cd relatos-de-papel
npm install
cp .env.example .env
npm run dev
```

## Ejecución con Docker Compose

```bash
cp .env.example .env
docker compose up --build
```

Esto levanta:

- PostgreSQL de catálogo con datos de ejemplo.
- PostgreSQL de órdenes con historial de ejemplo.
- Eureka.
- Catalogue Service.
- Orders Service.
- API Gateway.

## Verificación rápida

- Eureka: `http://localhost:8761`
- Gateway health: `http://localhost:8080/actuator/health`
- Gateway routes: `http://localhost:8080/actuator/gateway/routes`
- Catálogo vía Gateway: `http://localhost:8080/api/catalogue/books`
- Órdenes recientes vía Gateway: `http://localhost:8080/api/orders/users/1/recent`

## Build y pruebas mínimas

Backend:

```bash
cd backend-relatos
mvn clean test
mvn clean package
```

Frontend:

```bash
cd relatos-de-papel
npm install
npm run build
```

## Pruebas manuales sugeridas

1. Confirmar que Eureka muestra `api-gateway`, `catalogue-service` y `orders-service`.
2. Consultar `GET /api/catalogue/books` por Gateway.
3. Buscar por título con `GET /api/catalogue/books/search?title=Vol. 1`.
4. Consultar detalle `GET /api/catalogue/books/1`.
5. Probar disponibilidad `GET /api/catalogue/books/1/availability?quantity=2`.
6. Crear orden:

```json
{
  "userId": 1,
  "userEmail": "lucia@relatosdepapel.com",
  "items": [
    { "bookId": 1, "quantity": 2 },
    { "bookId": 2, "quantity": 1 }
  ]
}
```

7. Consultar `GET /api/orders/users/1/recent`.
8. Completar compra desde el frontend en `/checkout`.
9. Verificar pedidos en `/perfil`.

## Postman y casos negativos

La guía de requests está en [docs/postman-tests.md](/home/kdchaparrot/Unir/docs/postman-tests.md).

Incluye:

- Health checks.
- CRUD de catálogo.
- Búsqueda.
- Disponibilidad.
- Crear orden.
- Historial.
- Casos negativos de libro inexistente, stock insuficiente y libro oculto.

## Fuera de alcance

- Autenticación/autorización real.
- Descuento de inventario transaccional posterior a crear la orden.
- Nuevos microservicios adicionales.
- Elasticsearch.
