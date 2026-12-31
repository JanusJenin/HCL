# Database Design — Online Examination & Assessment Platform

Managed via Flyway migrations (`V1__init_schema.sql`, `V2__seed_roles.sql`, `V3__add_test_instructions.sql`, `V4__support_student_test_assignments.sql`, `V5__email_otp_verification.sql`) and validated by Hibernate (`ddl-auto: validate`).

## Tables & Relationships (17 Tables)

1. **`role` (`Role`)** — Stores `ADMIN`, `FACULTY`, `STUDENT`.
   - `1 : N` with `app_user`.
2. **`app_user` (`AppUser`)** — Core login account (`email` unique, `password_hash`, `enabled`, `email_verified`, `email_verified_at` added in `V5`, `token_version`).
   - `N : 1` with `role`.
   - `1 : 1` with `student` or `faculty`.
   - `1 : N` with `email_verification_otp`.
3. **`email_verification_otp` (`EmailVerificationOtp`)** — Added in `V5`; stores BCrypt-hashed 6-digit OTPs (`user_id` FK, `otp_hash`, `purpose`, `expires_at`, `attempts`, `max_attempts`, `consumed`, `consumed_at`, `invalidated`, `created_at`, `idx_email_otp_user_active`).
4. **`batch` (`Batch`)** — Student cohort (`code` unique, `department`, `academic_year`).
   - `1 : N` with `student` and `test_assignment`.
5. **`student` (`Student`)** — Student profile (`user_id` unique FK, `roll_number` unique, `batch_id` FK).
6. **`faculty` (`Faculty`)** — Faculty profile (`user_id` unique FK, `employee_code` unique, `department`).
7. **`question` (`QuestionEntity`)** — Question bank item (`question_type`, `difficulty`, `marks`, `negative_marks`, `created_by` FK -> `faculty`).
8. **`` `option` `` (`QuestionOption`)** — Answer choices (`question_id` FK, `is_correct`, unique `(question_id, display_order)`). Quoted because `OPTION` is a MySQL reserved keyword.
9. **`tag` (`Tag`)** — Unique tag labels.
10. **`question_tag`** — Join table (`M : N` between `question` and `tag`, PK `(question_id, tag_id)`).
11. **`test` (`Test`)** — Examination header (`duration_minutes`, `start_time`, `end_time`, `instructions`, `total_marks`, `passing_marks`, `negative_marking_enabled`, `randomize_questions`, `randomize_options`, `status`, `results_published`). `V3` added `instructions TEXT NULL`.
12. **`test_section` (`TestSection`)** — Ordered sections inside a `test` (`uk_test_section_order`).
13. **`test_question` (`TestQuestion`)** — Maps bank `question` to a `test_section` with test-level marks (`uk_test_question_unique` on `(test_id, question_id)`).
14. **`test_assignment` (`TestAssignment`)** — Assigns a `PUBLISHED` `test` to a `batch` or an individual `student` (`uk_test_assignment_test_batch`, `uk_test_assignment_test_student`, `assigned_by`, `assigned_at`). Extended in `V4`.
15. **`attempt` (`Attempt`)** — Tracks student attempt (`uk_attempt_test_student`, `started_at`, `expires_at`, `status`, `@Version` optimistic lock, `idx_attempt_status_expires`).
16. **`attempt_answer` (`AttemptAnswer`)** — Stores autosaved selections (`uk_attempt_answer_unique` on `(attempt_id, test_question_id)`).
17. **`result` (`Result`)** — Evaluation summary (`uk_result_attempt_id`, `obtained_marks`, `percentage`, `passed`, `published`).
