# Student Course Database – Schema Diagram

The database has three tables. Students and courses are connected through the enrollments table.

```mermaid
erDiagram
    STUDENTS ||--o{ ENROLLMENTS : has
    COURSES ||--o{ ENROLLMENTS : includes

    STUDENTS {
        INT student_id PK
        VARCHAR student_name
        VARCHAR email UK
        VARCHAR department
        YEAR admission_year
    }

    COURSES {
        INT course_id PK
        VARCHAR course_name
        VARCHAR course_code UK
        TINYINT credits
    }

    ENROLLMENTS {
        INT enrollment_id PK
        INT student_id FK
        INT course_id FK
        DATE enrollment_date
        DECIMAL marks
        VARCHAR grade
    }
```

## Relationship

- One student can have more than one enrollment.
- One course can have many students enrolled in it.
- Each enrollment belongs to one student and one course.
- The combination of `student_id` and `course_id` is unique, so the same student cannot be enrolled in the same course twice.
