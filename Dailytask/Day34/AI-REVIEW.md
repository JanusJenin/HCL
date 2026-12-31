# Day 34 – AI Integration Review Log

Use Copilot to generate a CRUD module, then compare its output with this checklist. The current `BooksCrudApplication.java` is a reference implementation; record the actual Copilot-generated issues and evidence after completing the prompt exercise.

## Prompt to use
"Generate a Spring Boot Books CRUD module with request/response DTOs, repository, service and REST controller. Include validation, pagination and correct HTTP status codes."

## Five issues to check and the correction expected

| No. | Common generated-code issue | Correction in the reference module |
|---|---|---|
| 1 | Returning persistence entities directly | Uses BookResponse DTO |
| 2 | Missing request validation | Uses @NotBlank, @Positive and @Valid |
| 3 | Field injection | Uses constructor injection |
| 4 | Missing not-found handling | Returns a 404 ProblemDetail |
| 5 | Returning every record in one response | Adds bounded page and size parameters |

## Review checklist
- [ ] Run the Copilot prompt and save the generated output.
- [ ] Identify at least five real issues in that output.
- [ ] Apply and test each correction.
- [ ] Record the actual issue, changed file and test evidence below.
- [ ] Keep only code that is understood and verified.

## Actual Copilot review evidence
- Prompt/output reference: [Add link or screenshot]
- Issues found: [Record actual issues]
- Fix commits: [Add commit references]
- Tests run: [Add actual results]

Do not claim that the five reference issues were found in Copilot output unless the generated output was actually reviewed.
