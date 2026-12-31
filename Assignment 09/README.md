# Assignment 9 — Logging and Monitoring

Run the Spring Boot app with `mvn spring-boot:run`, then call `GET http://localhost:8080/api/demo`.

## Log-level choices
- INFO: application startup and normal lifecycle milestones.
- WARN: invalid user input or validation failures that do not stop the service.
- ERROR: unexpected service failures, with a stack trace and correlation ID.
- DEBUG: temporary diagnostic detail; avoid enabling broadly in production.

## Correlation ID
The request filter accepts a safe incoming `X-Correlation-ID` or creates a UUID. It places the value in MDC, returns it in the response header, and removes it after the request. This helps connect logs for one request.

## Sanitized sample log extract
```text
2026-12-31 10:00:00 INFO  [cid=6f2b...] Request completed method=GET path=/api/demo status=200
2026-12-31 10:00:03 WARN  [cid=9a10...] Validation failed field=quantity reason=must-be-positive
2026-12-31 10:00:08 ERROR [cid=4c31...] Service operation failed operation=load-report
```
These are illustrative sanitized examples, not captured runtime output. Never log passwords, authorization headers, JWTs, refresh tokens, payment details, or unnecessary personal data.

## Production monitoring checklist
- Availability: health/readiness checks, uptime, dependency health, alert on sustained failures.
- Latency: p50/p95/p99 response time and slow endpoint alerts.
- Errors: 4xx/5xx rate, exception count, failed jobs, authentication anomalies.
- Resources: CPU, memory, heap/GC, disk, connection pools, thread pools.
- Operations: dashboards, alert ownership, escalation, retention, backup/recovery checks.
- Security/privacy: redact secrets and personal data; restrict log access and retention.
