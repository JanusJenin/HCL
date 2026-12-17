# Day 28 - RESTful API Development Part 1

## Objective
Build a Books REST API using Spring Boot, controller mappings, DTOs, path variables, query parameters and ResponseEntity.

## Endpoints
- GET /api/v1/books
- GET /api/v1/books/{id}
- GET /api/v1/books?title=java
- POST /api/v1/books
- PUT /api/v1/books/{id}
- DELETE /api/v1/books/{id}

This exercise uses in-memory storage. Data resets when the application restarts.

## Run
```powershell
mvn clean package
mvn spring-boot:run
```

Base URL: http://localhost:8080/api/v1/books

## Test with Postman
POST JSON body:
```json
{
  "title": "Java Basics",
  "author": "Ravi",
  "price": 450.00
}
```
A successful create returns 201 Created and a Location header. Delete returns 204 No Content.

## Submission
- [x] CRUD endpoints.
- [x] Request and response DTO records.
- [x] Query parameter search.
- [x] Correct 201 and 204 responses.
- [ ] Add Postman screenshots.
