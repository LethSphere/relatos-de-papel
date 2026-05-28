# Pruebas tipo Postman

Base URL:

```text
http://localhost:8080
```

## Health

`GET /actuator/health`

`GET /actuator/gateway/routes`

## Catalogue

`GET /api/catalogue/books`

`GET /api/catalogue/books/search?title=Vol. 1`

`GET /api/catalogue/books/search?author=Lucía&category=Fantasía&visible=true`

`GET /api/catalogue/books/1`

`GET /api/catalogue/books/1/availability?quantity=2`

`POST /api/catalogue/books`

```json
{
  "title": "Arquitectura de microservicios aplicada",
  "author": "Equipo Relatos",
  "publicationDate": "2026-05-28",
  "category": "Tecnología",
  "isbn": "9780300999999",
  "rating": 4.8,
  "visible": true,
  "stock": 12,
  "price": 29.90,
  "description": "Libro creado para validar el CRUD de catálogo.",
  "imageUrl": "https://images.unsplash.com/photo-1544947950-fa07a98d237f?auto=format&fit=crop&w=900&q=80"
}
```

`PUT /api/catalogue/books/1`

`PATCH /api/catalogue/books/1`

```json
{
  "stock": 3,
  "visible": false
}
```

`DELETE /api/catalogue/books/120`

## Orders

`POST /api/orders`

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

`GET /api/orders/1`

`GET /api/orders/users/1/recent`

`GET /api/orders/users/1`

## Casos negativos

Libro inexistente:

`POST /api/orders`

```json
{
  "userId": 1,
  "userEmail": "lucia@relatosdepapel.com",
  "items": [
    { "bookId": 9999, "quantity": 1 }
  ]
}
```

Stock insuficiente:

`POST /api/orders`

```json
{
  "userId": 1,
  "userEmail": "lucia@relatosdepapel.com",
  "items": [
    { "bookId": 1, "quantity": 999 }
  ]
}
```

Libro oculto:

Usa un libro marcado como `visible=false` en el DML, por ejemplo `bookId=14`.

```json
{
  "userId": 1,
  "userEmail": "lucia@relatosdepapel.com",
  "items": [
    { "bookId": 14, "quantity": 1 }
  ]
}
```
