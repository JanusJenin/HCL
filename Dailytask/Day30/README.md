# Day 30 - Validation and Error Handling

Add Bean Validation to request DTOs and a global exception handler.

## Rules
- title: @NotBlank and @Size(max = 120)
- author: @NotBlank
- price: @Positive
- ISBN: custom @ValidIsbn constraint

Use @Valid in controller methods and @RestControllerAdvice for errors. Return HTTP 400 with ProblemDetail and field-level validation messages. Missing resources return 404. Do not expose stack traces.

## Example response
```json
{"title":"Bad Request","status":400,"detail":"Request validation failed","errors":{"title":"must not be blank","price":"must be greater than 0"}}
```

Test blank title, negative price and invalid ISBN. Each invalid request must return 400, not 500.