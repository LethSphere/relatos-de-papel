# Relatos de Papel

Actividad 3 del proyecto con foco en asincronía, autenticación y despliegue local.

## Arquitectura

- `relatos-de-papel`: frontend React + Vite.
- `backend-relatos/eureka-server`: registro y descubrimiento.
- `backend-relatos/gateway`: único punto de entrada HTTP/WebSocket.
- `backend-relatos/users-service`: autenticación phantom token, JWT interno y perfil.
- `backend-relatos/catalogue-service`: catálogo público y escrituras protegidas.
- `backend-relatos/orders-service`: pedidos protegidos y publicación asíncrona de eventos.
- `backend-relatos/comms-service`: consumo de eventos, correo SMTP y chat WebSocket con Gemini.
- `Redis`: almacenamiento efímero `opaqueToken -> JWT`.
- `RabbitMQ`: bus de eventos para `ORDER_CREATED`.
- `PostgreSQL`: bases separadas para `catalogue`, `orders` y `users`.

## Flujo de autenticación

1. El frontend llama `POST /api/auth/token` por Gateway con email y contraseña.
2. `users-service` valida credenciales, genera un JWT interno y un token opaco externo.
3. `users-service` guarda `opaqueToken -> JWT` en Redis y devuelve al frontend solo el token opaco.
4. El frontend guarda el token opaco y lo envía como `Authorization: Bearer <opaqueToken>`.
5. El Gateway valida el token opaco contra `users-service` usando descubrimiento por Eureka.
6. Si es válido, el Gateway agrega el header `accessToken` con el JWT interno y reenvía la petición al microservicio protegido.

## Flujo de pedidos y asincronía

1. El frontend llama `POST /api/orders` por Gateway.
2. `orders-service` toma el usuario desde el JWT interno, valida disponibilidad contra `catalogue-service` usando nombre de servicio.
3. Se persiste el pedido en PostgreSQL.
4. Tras el commit, `orders-service` publica `ORDER_CREATED` en RabbitMQ.
5. `comms-service` consume el evento y envía el correo de confirmación por SMTP/Gmail.

## Flujo de soporte WebSocket

1. El frontend abre `ws://localhost:8080/ws/support` o `wss://...` según entorno.
2. El Gateway enruta el socket a `comms-service`.
3. `comms-service` recibe el mensaje, consulta contexto básico de catálogo y llama Gemini si hay API key.
4. La respuesta vuelve al frontend por el mismo WebSocket.

## Estado frente a los objetivos

- Integración frontend-backend vía Gateway: `implementado`.
- Registro en Eureka: `implementado` para `gateway`, `catalogue-service`, `orders-service`, `users-service`, `comms-service`.
- Comunicación interna por nombre de servicio: `implementado`.
- Phantom token pattern: `implementado`.
- Validación de token opaco en Gateway: `implementado`.
- Header `accessToken` a microservicios protegidos: `implementado`.
- Separación público/protegido: `implementado`.
- Eventos asíncronos de pedidos: `implementado con RabbitMQ`.
- WebSocket para atención al cliente: `implementado`.
- SMTP/Gmail y Gemini: `implementado por configuración`.
- Dockerización backend: `implementado`.
- SQL DDL/DML: `implementado en /sql`.
- Documentación mínima: `implementada`.
- Elasticsearch: `pendiente intencionalmente`. Se deja fuera en esta entrega para priorizar requisitos obligatorios. El catálogo sigue con búsqueda JPA/SQL y el README deja esta nota explícita.

## Requisitos previos

- Java 17
- Maven 3.9+
- Node.js 20+
- npm 10+
- Docker y Docker Compose para despliegue local completo

## Variables de entorno

Usa [.env.example](/home/kdchaparrot/Unir/.env.example) como base.

Variables principales:

- `FRONTEND_ORIGIN`
- `JWT_SECRET`
- `JWT_EXPIRATION_MINUTES`
- `OPAQUE_TOKEN_EXPIRATION_MINUTES`
- `CATALOGUE_DB_*`
- `ORDERS_DB_*`
- `USERS_DB_*`
- `REDIS_*`
- `RABBITMQ_*`
- `ORDERS_EVENTS_*`
- `SMTP_*`
- `SUPPORT_EMAIL_FROM`
- `GEMINI_API_KEY`
- `GEMINI_MODEL`

Frontend:

- `VITE_API_BASE_URL`

## SQL

Scripts usados para inicialización local y Docker:

- [sql/init-catalogue.sql](/home/kdchaparrot/Unir/sql/init-catalogue.sql)
- [sql/init-orders.sql](/home/kdchaparrot/Unir/sql/init-orders.sql)
- [sql/init-users.sql](/home/kdchaparrot/Unir/sql/init-users.sql)

Credenciales de prueba:

- Cliente: `lucia@relatosdepapel.com` / `123456`
- Admin: `admin@relatosdepapel.com` / `123456`

## Ejecutar con Docker

1. Crear archivo de entorno:

```bash
cp .env.example .env
```

2. Completar al menos `JWT_SECRET`. Si quieres correo real y Gemini, completa también `SMTP_*` y `GEMINI_API_KEY`.

3. Levantar servicios:

```bash
docker compose up --build
```

Servicios expuestos:

- Eureka: `http://localhost:8761`
- Gateway: `http://localhost:8080`
- RabbitMQ UI: `http://localhost:15672`
- Users service: `http://localhost:8083`
- Catalogue service: `http://localhost:8081`
- Orders service: `http://localhost:8082`
- Comms service: `http://localhost:8084`

## Ejecutar backend sin Docker

1. Crear bases:

```sql
CREATE DATABASE relatos_catalogue_db;
CREATE DATABASE relatos_orders_db;
CREATE DATABASE relatos_users_db;
```

2. Cargar scripts:

```bash
psql -U postgres -d relatos_catalogue_db -f sql/init-catalogue.sql
psql -U postgres -d relatos_orders_db -f sql/init-orders.sql
psql -U postgres -d relatos_users_db -f sql/init-users.sql
```

3. Levantar Redis y RabbitMQ localmente.

4. Levantar Eureka:

```bash
cd backend-relatos
mvn -pl eureka-server spring-boot:run
```

5. Levantar servicios:

```bash
cd backend-relatos
DB_URL=jdbc:postgresql://localhost:5434/relatos_users_db DB_USER=postgres DB_PASSWORD=postgres REDIS_HOST=localhost JWT_SECRET='change-me-super-secret-key-change-me-super-secret-key' mvn -pl users-service spring-boot:run

DB_URL=jdbc:postgresql://localhost:5432/relatos_catalogue_db DB_USER=postgres DB_PASSWORD=postgres JWT_SECRET='change-me-super-secret-key-change-me-super-secret-key' mvn -pl catalogue-service spring-boot:run

DB_URL=jdbc:postgresql://localhost:5433/relatos_orders_db DB_USER=postgres DB_PASSWORD=postgres JWT_SECRET='change-me-super-secret-key-change-me-super-secret-key' RABBITMQ_HOST=localhost mvn -pl orders-service spring-boot:run

RABBITMQ_HOST=localhost FRONTEND_ORIGIN=http://localhost:5173 SMTP_HOST=smtp.gmail.com GEMINI_API_KEY='' mvn -pl comms-service spring-boot:run

FRONTEND_ORIGIN=http://localhost:5173 mvn -pl gateway spring-boot:run
```

## Ejecutar frontend

1. Usar Node 20.
2. Crear `.env` desde [relatos-de-papel/.env.example](/home/kdchaparrot/Unir/relatos-de-papel/.env.example).
3. Ejecutar:

```bash
cd relatos-de-papel
npm install
npm run dev
```

Si tu shell aún apunta a Node 12, usa `nvm use 20` antes de `npm run dev`.

## Endpoints principales

Públicos:

- `POST /api/auth/token`
- `POST /api/auth/validate`
- `POST /api/auth/refresh`
- `GET /api/catalogue/books`
- `GET /api/catalogue/books/search`
- `GET /api/catalogue/books/{id}`
- `GET /api/catalogue/books/{id}/availability`
- `GET /actuator/health`

Protegidos:

- `GET /api/users/profile`
- `POST /api/orders`
- `GET /api/orders/me`
- `GET /api/orders/me/recent`
- `GET /api/orders/{orderId}`
- `POST|PUT|PATCH|DELETE /api/catalogue/books...`

Comms:

- `GET /api/comms/health`
- `WS /ws/support`

## Pruebas manuales sugeridas

1. Verificar Eureka con `users-service`, `catalogue-service`, `orders-service`, `comms-service` y `api-gateway`.
2. Hacer login con `POST /api/auth/token`.
3. Consultar `GET /api/users/profile` usando `Authorization: Bearer <opaqueToken>`.
4. Consultar catálogo por Gateway.
5. Crear pedido real con:

```json
{
  "items": [
    { "bookId": 1, "quantity": 1 },
    { "bookId": 2, "quantity": 2 }
  ]
}
```

6. Consultar `GET /api/orders/me/recent`.
7. Verificar en RabbitMQ que se consume `ORDER_CREATED`.
8. Verificar correo SMTP si configuraste `SMTP_*`.
9. Probar el chat en `/soporte`.

## Evidencias recomendadas para la video-memoria

- Eureka mostrando los cinco servicios registrados.
- Login real y consulta a `/api/users/profile`.
- Creación de pedido desde el frontend.
- Consumo del evento en logs de `orders-service` y `comms-service`.
- Correo enviado o log de envío.
- Chat WebSocket respondiendo desde Gemini o fallback controlado.
- `docker compose up --build` funcionando.

## Validación realizada

Backend:

```bash
cd backend-relatos
mvn test
mvn -DskipTests package
```

Frontend:

```bash
cd relatos-de-papel
export PATH=$HOME/.nvm/versions/node/v20.20.2/bin:$PATH
npm run build
npm run lint
```
