# Spring Core, Spring Boot, and REST

This assignment demonstrates a layered Spring Boot REST API for student record management.

## Layer responsibilities
- **Controller:** maps HTTP requests and returns responses.
- **Service:** applies student-management rules and coordinates operations.
- **Repository:** uses Spring Data JPA for database access.
- **Entity:** maps the Student class to the students database table.
- **DTO:** separates API request and response data from the persistence entity.
- **Validation:** Jakarta Bean Validation annotations are activated with `@Valid`.
- **Exception handling:** `@RestControllerAdvice` returns consistent JSON errors.
- **OpenAPI:** Springdoc provides Swagger UI and the OpenAPI specification.

## Database
H2 in-memory database is configured for local execution. Student records are stored in the `students` table. The email column is unique.

## API operations
| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/students` | List all students |
| GET | `/api/students/{id}` | Find one student |
| POST | `/api/students` | Create a student |
| PUT | `/api/students/{id}` | Replace all editable fields |
| PATCH | `/api/students/{id}` | Update only supplied fields |
| DELETE | `/api/students/{id}` | Delete a student |

## Validation and errors
Name, email, department, age, and phone number are validated. The API returns HTTP 400 for invalid data, 404 when a student is missing, and 409 for duplicate email conflicts.
