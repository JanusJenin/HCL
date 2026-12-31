# Day 34 – AI Integration Review Log

Use this log while generating a CRUD module with Copilot. Record the actual prompt, output and test evidence after running the exercise.

| No. | Issue to check in generated code | Expected correction | Verified |
|---|---|---|---|
| 1 | Controller returns JPA entity directly | Return response DTO | To be tested |
| 2 | Request body has no validation | Add DTO constraints and @Valid | To be tested |
| 3 | Field injection is used | Use constructor injection | To be tested |
| 4 | Collection endpoint returns all rows | Add Pageable and sorting | To be tested |
| 5 | Multi-step business operation has no transaction | Add @Transactional and rollback test | To be tested |

## Review checklist
- [ ] Read and understand every generated class.
- [ ] Check REST verbs and status codes.
- [ ] Check validation and global error handling.
- [ ] Check authorization and data exposure.
- [ ] Run tests and record results.
- [ ] Keep only code that is understood and verified.

Do not mark an issue as fixed until the change has been implemented and tested.
