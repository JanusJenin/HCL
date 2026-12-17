# Assignment 6 - Submission Notes

## Architecture
The project follows a layered Spring Boot structure:
- **Controller:** maps HTTP requests and responses.
- **Service:** contains student-management rules and coordinates operations.
- **Repository:** uses Spring Data JPA for database access.
- **Entity:** maps Student objects to the database table.
- **DTO:** separates incoming request data and outgoing response data from the entity.
- **Validation:** Jakarta Bean Validation annotations and @Valid check request values.
- **Exception handling:** @RestControllerAdvice returns consistent JSON errors.
- **OpenAPI:** Springdoc provides Swagger UI and the OpenAPI specification.

H2 is an in-memory database for easy local execution.

## Endpoints
| Method | Endpoint | Purpose |
|---|---|---|
| GET | /api/students | List students |
| GET | /api/students/{id} | Get one student |
| POST | /api/students | Create student (201) |
| PUT | /api/students/{id} | Replace student fields |
| PATCH | /api/students/{id} | Update supplied fields only |
| DELETE | /api/students/{id} | Delete student (204) |

Base URL: http://localhost:8080
Swagger UI: http://localhost:8080/swagger-ui.html
OpenAPI JSON: http://localhost:8080/v3/api-docs

## Example create request
```json
{"name":"Arun","email":"arun@example.com","department":"EIE","age":21,"phoneNumber":"9876543210"}
```

## Example error response
```json
{"timestamp":"2026-12-17T10:00:00Z","status":400,"error":"Bad Request","message":"Validation failed","fieldErrors":{"email":"Enter a valid email address"}}
```

## Test evidence status
Automated tests are included in src/test. Run `mvn clean test` and record the actual Maven result. Use the Postman collection to test each endpoint. The API test results and screenshots are not claimed as completed until the requests have actually been run. Capture real Swagger UI/Postman screenshots in a screenshots folder after local execution.
