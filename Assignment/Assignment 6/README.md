# Assignment 6 - Spring Core, Spring Boot, and REST

A Spring Boot REST API for managing student records.

## Technologies
Java 21, Spring Boot 3.4.5, Spring Web, Spring Data JPA, Bean Validation, H2, Maven, Springdoc OpenAPI, JUnit 5, and Mockito.

## Run
Open PowerShell in this folder and run:
```powershell
mvn spring-boot:run
```
Run tests:
```powershell
mvn clean test
```

## API links
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- H2 console: http://localhost:8080/h2-console

## Endpoints
| Method | Endpoint | Purpose |
|---|---|---|
| GET | /api/students | Get all students |
| GET | /api/students/{id} | Get student by ID |
| POST | /api/students | Create student |
| PUT | /api/students/{id} | Replace student |
| PATCH | /api/students/{id} | Partially update student |
| DELETE | /api/students/{id} | Delete student |

The source code uses separate controller, service, repository, entity, and DTO layers. Request validation uses @Valid and Jakarta Bean Validation. Centralized JSON errors are handled by @RestControllerAdvice.

See docs/SUBMISSION.md for architecture, request examples, and test-evidence instructions. Import postman/Student-Management-API.postman_collection.json into Postman for endpoint testing.
