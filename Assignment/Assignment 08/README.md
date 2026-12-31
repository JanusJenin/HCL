# Assignment 8 — Backend Testing and Code Quality

Run `mvn clean verify`. Tests use JUnit 5, parameterized tests, Mockito, and MockMvc. JaCoCo creates HTML coverage at `target/site/jacoco/index.html` and XML at `target/site/jacoco/jacoco.xml`.

The example grade service assigns FAIL below 50, PASS from 50–74, and DISTINCTION from 75. Marks outside 0–100 are rejected.

## Coverage: what it means
Coverage reports which lines/branches were executed by tests. It does not prove that assertions are correct, requirements are complete, edge cases are understood, or the application is free of defects. High coverage is useful evidence, not a quality guarantee.

## Quality / defect summary
- Boundary values are tested with parameterized tests.
- Invalid marks are rejected.
- Mockito verifies repository interaction and missing-student behavior.
- MockMvc checks a real Spring MVC endpoint.
- Run a SonarQube scan only if a local/server instance is available; record the actual findings and severity below. No scan result is fabricated.
- Evidence: attach actual Maven output and JaCoCo report screenshots/export under `evidence/`.
