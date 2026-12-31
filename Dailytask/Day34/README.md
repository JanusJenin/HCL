# Day 34 - AI Integration with Spring Boot

Use Copilot to generate a CRUD module, then review the result before accepting it.

## Prompt
"Generate a Spring Boot Books CRUD module with request/response DTOs, service, JpaRepository and REST controller. Include validation, pagination and correct HTTP status codes."

## Find and fix at least five issues
1. Entity exposed directly as a response.
2. Wrong HTTP status code.
3. Action verbs in resource URLs.
4. Missing @Valid.
5. Field injection instead of constructor injection.
6. No pagination.
7. Missing @Transactional for multi-step operations.

Use DTOs, constructor injection, validation, ResponseEntity, Pageable and transactions where required.

AI output is only a draft. Test every accepted change. Never include credentials or personal data in prompts.

## Reference CRUD module
Run with `mvn spring-boot:run`.
- GET `/api/v1/books?page=0&size=10`
- GET `/api/v1/books/{id}`
- POST `/api/v1/books`
- PUT `/api/v1/books/{id}`
- DELETE `/api/v1/books/{id}`

The sample uses DTOs, constructor injection, validation, 201/204 responses and 404 ProblemDetail. The AI-REVIEW.md file is a checklist; add actual Copilot review evidence after running the prompt.
