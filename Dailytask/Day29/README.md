# Day 29 - RESTful API Development Part 2

Extend the Day 28 Books API with PATCH, nested resources and content negotiation.

## Required endpoints
- PATCH /api/v1/books/{id} updates only supplied fields.
- GET /api/v1/authors/{authorId}/books returns books for one author.
- GET /api/v1/books supports JSON and XML based on the Accept header.

## PATCH example
```http
PATCH /api/v1/books/1
Content-Type: application/json

{"price": 525.00}
```
Omitted fields remain unchanged. Unknown IDs return 404.

## Run and test
```bash
mvn spring-boot:run
```
Import `postman/Books-API-Day29.postman_collection.json` into Postman. Try both Accept headers and verify that PATCH changes only the supplied field.

The API uses in-memory storage, so records reset when the application restarts.
