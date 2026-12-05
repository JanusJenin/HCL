# Day 18 - Project Review

## Work completed
- Converted the denormalized college registration example into a relational schema in 3NF.
- Added primary keys, candidate keys, foreign keys, unique constraints and check constraints.
- Modeled 1:N and M:N relationships with foreign keys and junction tables.
- Prepared the database schema for the Online Examination Platform project (JFS-03).
- Added indexes for common lookup and reporting columns.
- Wrote join queries for faculty question counts, question tags and student exam progress.

## Normalization explanation
**1NF:** Values are atomic and repeating course columns are not stored in one row.

**2NF:** Registration facts are separated from student and course-offering details, so non-key attributes depend on the whole registration key.

**3NF:** Course name and credits depend on course_id; faculty name and department depend on faculty_id. These attributes are not repeated in the registration table.

## Design decisions
- Surrogate integer primary keys are used for stable row identity.
- Email is unique and can serve as a candidate key for a user.
- `question_tag` and `section_question` resolve many-to-many relationships.
- `DECIMAL` is used for marks and fees instead of floating-point types.
- Foreign keys and unique constraints protect data integrity.

## Review notes
The SQL targets MySQL 8.x. Execute scripts in the order described in README.md. The output files document expected sample rows and the intended relationships; they are not screenshots from a live database execution.

## Further improvement
Add role-specific permissions, audit history, pagination-oriented indexes and transaction handling when implementing the full application.
