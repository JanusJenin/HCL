# Day 18 - Online Examination Platform ER Diagram

The diagram models the core entities listed for the Online Examination & Assessment Platform (JFS-03).

```mermaid
erDiagram
    APP_USER ||--o{ QUESTION : creates
    APP_USER ||--o{ EXAM_TEST : creates
    APP_USER ||--o{ TEST_ASSIGNMENT : receives
    QUESTION ||--o{ QUESTION_OPTION : has
    QUESTION ||--o{ QUESTION_TAG : classified_by
    TAG ||--o{ QUESTION_TAG : labels
    EXAM_TEST ||--o{ TEST_SECTION : contains
    EXAM_TEST ||--o{ TEST_ASSIGNMENT : assigns
    TEST_SECTION ||--o{ SECTION_QUESTION : includes
    QUESTION ||--o{ SECTION_QUESTION : appears_in
    TEST_ASSIGNMENT ||--o{ ATTEMPT : allows
    ATTEMPT ||--o{ ATTEMPT_ANSWER : stores
    QUESTION ||--o{ ATTEMPT_ANSWER : answered
    QUESTION_OPTION ||--o{ ATTEMPT_ANSWER : selected
    ATTEMPT ||--o| EXAM_RESULT : produces

    APP_USER {
        bigint user_id PK
        varchar full_name
        varchar email UK
        varchar user_role
    }
    QUESTION {
        bigint question_id PK
        bigint created_by FK
        varchar question_type
        decimal marks
    }
    QUESTION_OPTION {
        bigint option_id PK
        bigint question_id FK
        boolean is_correct
    }
    TAG {
        bigint tag_id PK
        varchar tag_name UK
    }
    QUESTION_TAG {
        bigint question_id PK,FK
        bigint tag_id PK,FK
    }
    EXAM_TEST {
        bigint test_id PK
        bigint created_by FK
        varchar title
        smallint duration_minutes
    }
    TEST_SECTION {
        bigint section_id PK
        bigint test_id FK
        varchar section_name
    }
    TEST_ASSIGNMENT {
        bigint assignment_id PK
        bigint test_id FK
        bigint student_id FK
    }
    SECTION_QUESTION {
        bigint section_id PK,FK
        bigint question_id PK,FK
        smallint display_order
    }
    ATTEMPT {
        bigint attempt_id PK
        bigint assignment_id FK
        varchar attempt_status
    }
    ATTEMPT_ANSWER {
        bigint answer_id PK
        bigint attempt_id FK
        bigint question_id FK
        bigint selected_option_id FK
    }
    EXAM_RESULT {
        bigint result_id PK
        bigint attempt_id FK,UK
        decimal total_marks
        decimal marks_obtained
    }
```

## Cardinality notes
- **One-to-many:** one user can author many questions; one test can contain many sections and assignments.
- **Many-to-many:** questions and tags are connected through `question_tag`; sections and questions are connected through `section_question`.
- **One-to-zero-or-one:** an attempt may have no result while in progress, and at most one result after evaluation.
- **One-to-many:** an attempt stores answers for multiple questions.

The SQL implementation is in `code/02_online_examination_schema.sql`.
