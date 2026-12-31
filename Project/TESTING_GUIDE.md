# Testing Guide — Online Examination & Assessment Platform

## Automated Unit & Integration Tests (H2 MySQL-Compatibility Profile)
Run the full automated suite in PowerShell:
```powershell
mvn clean test
```

### Current Test Coverage (51 Backend Tests Passing)
1. **`SchemaMigrationTest` (1 test):**
   - Validates Flyway `V1`–`V5`, Hibernate entity mappings (`ddl-auto: validate`), seeded roles, and `JwtProperties` binding.
2. **`EmailServiceImplUnitTest` (2 Mockito unit tests):**
   - Verifies missing `MAIL_*` SMTP configuration throws `EmailDeliveryException` (`503` config error, never pretending email was sent) and wraps `MailSendException` failures cleanly.
3. **`EmailOtpVerificationIntegrationTest` (3 MockMvc end-to-end tests):**
   - Covers student registration validation (`invalid email`, `confirmPassword` mismatch, `duplicate email`), inactive account creation with BCrypt-hashed OTP and zero pre-verify JWT, unverified `403` vs wrong-password `401` anti-enumeration login protection, 5-attempt OTP lockout (`REQUIRES_NEW` counter persistence), 60s resend cooldown (`429` + `Retry-After`), prior OTP invalidation, 5-minute OTP expiry, Faculty creation verification email & Admin resend/approval, Admin preservation, and unauthorized `401`/`403` checks on Admin verification routes (via in-memory `TestMailCapture` under `test` profile).
2. **`JwtServiceTest` (3 unit tests):**
   - JWT generation and claim extraction.
   - Rejection when `tokenVersion` mismatches (after logout/password change) or when user is disabled.
   - Rejection of tampered tokens and invalid/short secrets.
3. **`AuthAndUserIntegrationTest` (3 MockMvc end-to-end tests):**
   - Student registration with BCrypt password verification and duplicate-email `409` rejection.
   - Login, invalid login (`401`), unauthenticated access (`401`), `GET/PUT /api/v1/users/me`, `logout` token invalidation, and `change-password` token invalidation.
   - `ADMIN`, `FACULTY`, and `STUDENT` RBAC enforcement (`403` checks), batch CRUD, admin user provisioning, status toggling, and self-disable prevention.
4. **`QuestionFactoryTest` (3 unit tests):**
   - Sealed `Question` creation (`Mcq`, `MultiSelect`, `TrueFalse`) via `QuestionFactory` and switch pattern matching.
   - Validation errors for wrong correct-option counts and invalid `TRUE_FALSE` labels.
   - Answer correctness evaluation across sealed types.
5. **`QuestionBankIntegrationTest` (2 MockMvc end-to-end tests):**
   - Question CRUD, duplicate rejection (`409`), keyword/type/difficulty/subject/tag filtering, pagination, tag replacement, safe delete, `STUDENT` `403` restriction, and `StudentQuestionResponse` correct-answer protection.
   - CSV bulk import (`POST /api/v1/questions/import`) handling valid rows, invalid rows, duplicate rows, and student restriction.
6. **`TestManagementIntegrationTest` (2 MockMvc end-to-end tests):**
   - Test creation, schedule/marks/duplicate validation, section management, Question Bank filter selection, `DRAFT -> PUBLISHED -> CLOSED` lifecycle, immutability after publish, `DRAFT` deletion, and `401`/`403` security enforcement.
7. **`TestAssignmentIntegrationTest` (1 MockMvc end-to-end test):**
   - Batch and individual student assignment, `DRAFT`/inactive-batch validation, duplicate `409` rejection, test & student assignment views, student active-window `GET /api/v1/tests/assigned` filtering, safe assignment removal, and attempt-protected deletion block.
8. **`AttemptManagementIntegrationTest` (1 MockMvc end-to-end test):**
   - Unauthenticated `401`, faculty `403`, unassigned student `403`, `DRAFT`/outside-window/expired-window `400`, duplicate attempt `409`, persisted question/option randomization order across fetches, single/section navigation, mark/unmark for review, correct-answer confidentiality, IDOR `403` block, server timer calculation, and expired attempt `AUTO_SUBMITTED` transition.
9. **`AutosaveAndResumeIntegrationTest` (1 MockMvc end-to-end test):**
   - Immediate answer save (`MCQ`), batch autosave (`MCQ` change, `MULTI_SELECT`, `TRUE_FALSE`), idempotent repeat saves without duplicates, answer clearing, invalid option/type `400` validation, IDOR `403` protection, `GET /resume` state restoration without answer leakage, `GET /history`, and rejection on `SUBMITTED` attempts.
10. **`AttemptSubmissionAndSchedulerIntegrationTest` (3 MockMvc & concurrency tests):**
   - Manual submission (including unanswered questions), duplicate `409` rejection, non-owner `403` block, post-submission answer modification block (`400`), and exact timestamps.
   - Pre-scheduler expiry enforcement (`PUT /answers` & `POST /submit` after `expiresAt` return `400` and commit `AUTO_SUBMITTED`).
   - `AttemptAutoSubmitScheduler` batched auto-submission ignoring active & already-submitted attempts, plus simultaneous manual vs. scheduled submission race safety.
11. **`ScoringStrategyTest` (3 unit tests):**
   - `StandardScoringStrategy` & `NegativeMarkingStrategy` scoring with decimal `BigDecimal` marks, unanswered `0.00`, and penalty-exceeding-marks rejection.
12. **`EvaluationIntegrationTest` (2 MockMvc & concurrency tests):**
   - Decimal marks, `MCQ`, `MULTI_SELECT` (exact & partial), `TRUE_FALSE`, unanswered `0.00`, negative marking enabled vs. disabled, `IN_PROGRESS` `400` block, duplicate `409` block, student `403` & non-owner faculty `403` restrictions, `ADMIN` access, `AUTO_SUBMITTED` evaluation, `CompletableFuture` bulk evaluation, and concurrent race evaluation safety.
13. **`ResultsAndPublishingIntegrationTest` (1 MockMvc end-to-end test):**
   - Staff result filtering (`testId`, `studentId`, `batchId`, `passed`, `published`), ownership scoping (`ADMIN` vs. owning `FACULTY` vs. other `FACULTY` `403`), pre-publish hiding (`403` on detail, `0` on `/my`), incomplete-evaluation publish block (`400`), duplicate publish block (`409`), post-publish student review with explanations, and IDOR `403` protection.
14. **`ResultReportBuilderAndCsvTest` (2 unit tests):**
   - `ResultReport.Builder` immutability (`List.copyOf` unmodifiable lists) and RFC 4180 CSV field escaping (commas, double quotes, LF/CRLF, UTF-8 bytes) plus safe filename generation.
15. **`AnalyticsAndCsvExportIntegrationTest` (1 MockMvc end-to-end test):**
   - Multiple evaluated results, zero-result test handling, pass/fail counts, `BigDecimal` average/highest/lowest marks, tied topper ranks (`1, 1, 3`), topper pagination, section-wise analytics, question difficulty index with division-by-zero safety (`NO_RESPONSES`), CSV downloads with escaping & secret suppression, unpublished student privacy, and `ADMIN`/owner `FACULTY` vs. other `FACULTY`/`STUDENT` `403` checks.
16. **`SecurityHardeningIntegrationTest` (3 MockMvc end-to-end tests):**
   - Missing/malformed/expired JWT `401`, disabled account `401`/`403`, identical `401` on bad password vs. nonexistent email, `confirmNewPassword` mismatch `400`, logout & password-change token invalidation, `STUDENT` `403` on ADMIN/FACULTY routes, cross-faculty IDOR `403` across tests/assignments/questions/attempts/analytics + scoped test listing, unpublished result privacy, negative-ID & invalid-body `400` validation, SQL/script-like search input safety, security response headers, zero `passwordHash`/`secret` leakage, and CORS allowed/disallowed origin checks.
17. **`AuthRateLimitIntegrationTest` (1 MockMvc end-to-end test):**
   - Verifies `AuthRateLimitFilter` enforces HTTP `429 Too Many Requests` with `Retry-After` and `Cache-Control: no-store` after exceeding configured auth request quota.
18. **`QuestionEvaluatorTest` (2 unit tests):**
   - Isolated unit tests verifying `QuestionEvaluator` Java 21 switch pattern matching for `MCQ`, `MULTI_SELECT` (exact, partial, superset), `TRUE_FALSE`, and null/empty selections.
19. **`AnalyticsServiceImplUnitTest` (2 Mockito unit tests):**
   - Empty question lists, out-of-range topper pagination, difficulty index threshold boundaries (`NO_RESPONSES`, `HARD`), and non-owning faculty `403` isolation.
20. **`EvaluationServiceImplUnitTest` (2 Mockito unit tests):**
   - Bounded `CompletableFuture` partial-failure isolation, empty pending-attempt short-circuiting, and pre-execution ownership rejection.
21. **`FullExamLifecycleIntegrationTest` (2 MockMvc end-to-end tests):**
   - Complete 12-step sequential lifecycle across Admin, Faculty, Student, Question Bank, Test, Assignment, Attempt, Save/Resume, Submit, Negative Marking Evaluation, Publish, Review, Analytics, and all 4 CSV downloads, plus empty-test publish rejection and concurrent `PUT /answers` thread-safety verification.
22. **`DatabaseTransactionAndPerformanceTest` (2 Spring Data + Hibernate Statistics tests):**
   - Database FK & unique constraint enforcement (`uk_user_email`, `uk_result_attempt_id`), `@Transactional` rollback verification, and Hibernate `Statistics` SQL count bounds (`<= 6` analytics queries across 10 evaluated students) plus pagination.
23. **`OpenApiDocumentationIntegrationTest` (1 MockMvc integration test):**
   - Verifies `GET /v3/api-docs` exposes `bearerAuth` HTTP Bearer JWT scheme, empty security on public `/login` & `/register`, `text/csv` `binary` schema on CSV exports, and all 62+ documented paths.

## Testing Live Against Local MySQL (`exam_platform`)
1. Ensure `.env` exists locally (copied from `.env.example`, never committed).
2. Optional first-time Admin bootstrap (via temporary PowerShell environment variables—do not commit):
   ```powershell
   $env:ADMIN_BOOTSTRAP_EMAIL="admin@examplatform.local"
   $env:ADMIN_BOOTSTRAP_PASSWORD="choose_a_strong_local_password"
   mvn spring-boot:run
   ```
3. Open Swagger UI at `http://localhost:8080/swagger-ui.html`:
   - Call `POST /api/v1/auth/login` to obtain a JWT.
   - Click **Authorize** in Swagger UI and enter the JWT token (without needing to type `Bearer ` manually in Swagger's HTTP Bearer dialog).
   - Test `/api/v1/batches`, `/api/v1/admin/users`, `/api/v1/auth/register`, `/api/v1/users/me`, and `/api/v1/auth/logout`.

## Frontend Automated Tests (Vitest + React Testing Library — 16 Tests Passing across 5 Files)
Located in `frontend/src/test/`:
- `apiAndServices.test.js` (3 tests): Bearer token header injection, `401` global `auth:unauthorized` dispatch & token clearing, and normalized error extraction.
- `authAndRoutes.test.jsx` (5 tests): Redirect to `/login` portal selection, `/faculty/login` with `expectedRole: 'FACULTY'`, `/admin/login` cross-role `403` rejection & `/student/login` render, `403` Unauthorized route guard, and Student dashboard load.
- `emailOtpVerification.test.jsx` (2 tests): Confirmation password validation, invalid OTP error message, Resend OTP action, verification success screen, and post-verification Student portal login.
- `registrationAndPublishValidation.test.jsx` (3 tests): Active batch dropdown population, auto-populated Department, redirect to `/verify-email` on registration, zero-batch empty state, and `< 10` vs `10` question publish validation.
- `examAttempt.test.jsx` (3 tests): Resumed MCQ attempt save/review/submit flow, `AUTO_SUBMITTED` expired view, and fake-timer verification proving the 30-second periodic dirty-only autosave fires while the 1-second timer ticks.

Run inside `frontend/`:
```powershell
npm.cmd test
npm.cmd run build
```

## Full-Stack E2E Integration Verification (Phase 17)
1. Ensure MySQL (`exam_platform`) is running and root `.env` + `frontend/.env` (`VITE_API_BASE_URL=http://localhost:8080`) are configured locally.
2. Start backend (`mvn spring-boot:run`) and frontend (`cd frontend; npm.cmd run dev`).
3. Verified **44/44** backend JUnit/MockMvc tests, **10/10** frontend Vitest tests, clean Vite production build (`dist/`), live MySQL HTTP end-to-end flows (Health, CORS preflight with `Content-Disposition`, Auth/RBAC/Logout/Password-change invalidation, Batch & User CRUD, Question Bank CRUD + CSV bulk import, Test creation/editing/sections/mapping/publishing/assignments, Student start/save/clear/review/resume/timer/IDOR `403`/submit/expiry `AUTO_SUBMITTED`, Bulk evaluation, Pre-publication isolation, Publishing, Analytics & all 4 CSV downloads), and live Chromium browser checks across Desktop (`1280x800`), Tablet (`768x1024`), and Mobile (`375x812`).
