# Day 31 - API Documentation

Document the Books API using OpenAPI 3 and Swagger UI.

## Run
```bash
mvn spring-boot:run
```

## URLs
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- Runtime OpenAPI JSON: http://localhost:8080/v3/api-docs

Use @Operation, @ApiResponse and @Schema. Add descriptions, request/response examples and error status codes for every endpoint.

## Export and verify
```bash
curl http://localhost:8080/v3/api-docs -o openapi.json
```

The committed `openapi.json` is a starter specification snapshot. Regenerate it from the running application before submission, then validate the exported file with an OpenAPI 3 validator.

- [ ] Swagger UI opens.
- [ ] Books endpoints appear.
- [ ] DTO schemas and examples are readable.
- [ ] 200, 201, 204, 400 and 404 responses are documented where applicable.
- [ ] Exported OpenAPI document passes validation.
