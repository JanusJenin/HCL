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