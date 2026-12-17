# Assignment 6 — Spring Core, Spring Boot, and REST

A standalone Spring Boot REST API for managing student records.

## Features

- Separate controller, service, repository, entity, and DTO responsibilities.
- GET, POST, PUT, PATCH, and DELETE operations.
- Bean Validation with `@Valid`.
- Centralized error handling with `@RestControllerAdvice`.
- OpenAPI documentation and Swagger UI.
- H2 in-memory database and automated service unit tests.

## Simple project structure

- `code/pom.xml` — Maven configuration.
- `code/src/` — Java source files (kept together in one folder).
- `code/resources/` — Application configuration.
- `code/test/` — Unit tests.
- `output/` — Postman collection and endpoint test checklist.
- `schema/` — API details and student data model.
- `SPRING-CORE-AND-REST.md` — Short architecture explanation.

## Run locally

Requirements: JDK 21 and Maven.

Open a terminal inside the `code` folder and run:

```bash
mvn clean test
mvn spring-boot:run
```

Application URL: `http://localhost:8080`

Swagger UI: `http://localhost:8080/swagger-ui.html`

OpenAPI JSON: `http://localhost:8080/v3/api-docs`

H2 Console: `http://localhost:8080/h2-console`

JDBC URL: `jdbc:h2:mem:studentdb`

Username: `sa`; password: leave blank.

## API

All student endpoints use the base path `/api/students`. See `schema/API-AND-DATA-MODEL.md` for methods, request formats, and response formats.

This project is independent. It does not use or modify the Online Examination Portal project.
