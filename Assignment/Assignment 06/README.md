# Assignment 6 — Spring Boot REST API

A simple student management REST API using Spring Boot.

## Features
- Student CRUD: GET, POST, PUT, PATCH, DELETE
- Bean Validation with `@Valid`
- Centralized error handling
- Swagger / OpenAPI documentation
- H2 database and a unit test

## Folders
- `code/` — all application and test files
- `output/` — test evidence and Postman collection

## Run
Open PowerShell in the `code` folder:

```powershell
mvn clean test
mvn spring-boot:run
```

Swagger UI: http://localhost:8080/swagger-ui.html

API base path: `/api/students`

See `API-AND-DATA-MODEL.md` for endpoint details. This assignment is separate from the Online Examination Portal.
