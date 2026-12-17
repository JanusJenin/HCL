# API Documentation — Online Examination & Assessment Platform

Base URL (local): `http://localhost:8080`  
Swagger UI: `http://localhost:8080/swagger-ui.html`  
OpenAPI Spec: `http://localhost:8080/v3/api-docs`

All endpoints return a consistent `ApiResponse<T>` JSON envelope (`success`, `message`, `data`, `timestamp`). Protected endpoints require header `Authorization: Bearer <jwt>`.

## Phase 2 Infrastructure
- `GET /actuator/health` — Public health check (`200 OK`)

## Phase 3: Authentication (`/api/v1/auth`)
| Method | Endpoint | Access | Description | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/auth/batches` | Public | List active batches for the registration dropdown | `200` |
| `POST` | `/api/v1/auth/register` | Public | Register unverified `STUDENT` (`confirmPassword`, active `batchCode`) & email 6-digit OTP | `201`, `400`, `404`, `409`, `429`, `503` |
| `POST` | `/api/v1/auth/verify-email` | Public | Verify 6-digit OTP, activate account, and mark `emailVerified=true` | `200`, `400`, `429` |
| `POST` | `/api/v1/auth/resend-otp` | Public | Resend 6-digit OTP with 60s cooldown & prior-OTP invalidation | `200`, `400`, `429`, `503` |
| `POST` | `/api/v1/auth/login` | Public | Authenticate email + password, enforce verified email & `expectedRole`, issue JWT | `200`, `400`, `401`, `403`, `429` |
| `POST` | `/api/v1/auth/logout` | Authenticated | Increment `tokenVersion` to invalidate current user's JWTs | `200`, `401` |
| `POST` | `/api/v1/auth/change-password` | Authenticated | Verify current password, update BCrypt hash, invalidate old JWTs | `200`, `400`, `401` |

## Phase 3: User Profile & Directory (`/api/v1/users`)
| Method | Endpoint | Access | Description | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/users/me` | Authenticated | View current user's profile and student/faculty details | `200`, `401` |
| `PUT` | `/api/v1/users/me` | Authenticated | Update own `fullName` and `phone` | `200`, `400`, `401` |
| `GET` | `/api/v1/users/students` | `ADMIN`, `FACULTY` | Paginated student list (optional `batchId` filter) | `200`, `401`, `403` |
| `GET` | `/api/v1/users/faculty` | `ADMIN` | Paginated faculty list | `200`, `401`, `403` |

## Phase 3: Admin User Management (`/api/v1/admin/users`)
| Method | Endpoint | Access | Description | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/admin/users` | `ADMIN` | Search/filter users (`role`, `enabled`, `search`, pagination) | `200`, `401`, `403` |
| `GET` | `/api/v1/admin/users/{id}` | `ADMIN` | Get user details by ID | `200`, `401`, `403`, `404` |
| `POST` | `/api/v1/admin/users/admins` | `ADMIN` | Create an `ADMIN` account | `201`, `400`, `401`, `403`, `409` |
| `POST` | `/api/v1/admin/users/faculty` | `ADMIN` | Create a `FACULTY` account (pending email verification) and send OTP email | `201`, `400`, `401`, `403`, `409`, `503` |
| `POST` | `/api/v1/admin/users/students` | `ADMIN` | Create a `STUDENT` account and profile | `201`, `400`, `401`, `403`, `409` |
| `PUT` | `/api/v1/admin/users/{id}` | `ADMIN` | Update user and student/faculty profile attributes | `200`, `400`, `401`, `403`, `404` |
| `PATCH` | `/api/v1/admin/users/{id}/status` | `ADMIN` | Enable or disable account (cannot disable self; revokes active JWTs) | `200`, `400`, `401`, `403`, `404` |
| `PATCH` | `/api/v1/admin/users/{id}/password` | `ADMIN` | Reset user password and revoke prior JWTs | `200`, `400`, `401`, `403`, `404` |
| `GET` | `/api/v1/admin/users/{id}/verification` | `ADMIN` | Check user's email verification status & active OTP metadata | `200`, `401`, `403`, `404` |
| `POST` | `/api/v1/admin/users/{id}/verification/resend` | `ADMIN` | Resend verification OTP email to a pending Faculty or Student user | `200`, `400`, `401`, `403`, `404`, `429`, `503` |
| `PATCH` | `/api/v1/admin/users/{id}/verification` | `ADMIN` | Admin-controlled explicit email verification update for institutional accounts | `200`, `400`, `401`, `403`, `404` |

## Phase 3: Batch Management (`/api/v1/batches`)
| Method | Endpoint | Access | Description | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/batches` | `ADMIN` | Create a student batch | `201`, `400`, `401`, `403`, `409` |
| `PUT` | `/api/v1/batches/{id}` | `ADMIN` | Update a batch | `200`, `400`, `401`, `403`, `404`, `409` |
| `GET` | `/api/v1/batches/{id}` | `ADMIN`, `FACULTY` | Get batch by ID | `200`, `401`, `403`, `404` |
| `GET` | `/api/v1/batches` | `ADMIN`, `FACULTY` | Paginated batch list (optional `activeOnly` filter) | `200`, `401`, `403` |

## Phase 4: Question Bank (`/api/v1/questions`)
All endpoints under `/api/v1/questions` require `ADMIN` or `FACULTY` role (`STUDENT` receives `403 Forbidden`).

| Method | Endpoint | Access | Description | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/questions` | `ADMIN`, `FACULTY` | Create an `MCQ`, `MULTI_SELECT`, or `TRUE_FALSE` question with options & tags | `201`, `400`, `401`, `403`, `409` |
| `GET` | `/api/v1/questions/{id}` | `ADMIN`, `FACULTY` | Get full question details by ID | `200`, `401`, `403`, `404` |
| `GET` | `/api/v1/questions` | `ADMIN`, `FACULTY` | Search & filter questions (`keyword`, `questionType`, `difficulty`, `subject`, `tag`, `activeOnly`, pagination) | `200`, `400`, `401`, `403` |
| `GET` | `/api/v1/questions/by-tag/{tagName}` | `ADMIN`, `FACULTY` | List active questions assigned to a specific tag | `200`, `400`, `401`, `403` |
| `PUT` | `/api/v1/questions/{id}` | `ADMIN`, `FACULTY` | Update question text, type, options, marks, and tags | `200`, `400`, `401`, `403`, `404`, `409` |
| `PUT` | `/api/v1/questions/{id}/tags` | `ADMIN`, `FACULTY` | Assign or replace tags on an existing question | `200`, `400`, `401`, `403`, `404` |
| `DELETE` | `/api/v1/questions/{id}` | `ADMIN`, `FACULTY` | Delete unused question, or archive (`active=false`) if linked to tests | `204`, `401`, `403`, `404` |
| `POST` | `/api/v1/questions/import` | `ADMIN`, `FACULTY` | Bulk import questions from `multipart/form-data` CSV (`file`) | `200`, `400`, `401`, `403` |

### CSV Bulk Import Format (`samples/sample_questions.csv`)
Required header row (12 columns):
```text
title,description,questionType,subject,topic,difficulty,marks,negativeMarks,explanation,options,correctOptions,tags
```
- `questionType`: `MCQ`, `MULTI_SELECT`, or `TRUE_FALSE`
- `difficulty`: `EASY`, `MEDIUM`, or `HARD`
- `options`: pipe-separated choices (`A|B|C|D`; for `TRUE_FALSE`, `True|False`)
- `correctOptions`: 1-based pipe-separated indexes (`2` for single choice, `1|3` for multi-select)
- `tags`: optional pipe-separated tags (`java|oop`)

## Phase 5: Examination & Test Management (`/api/v1/tests`)
All Phase 5 endpoints under `/api/v1/tests` require `ADMIN` or `FACULTY` role (`STUDENT` receives `403 Forbidden`).

| Method | Endpoint | Access | Description | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/tests` | `ADMIN`, `FACULTY` | Create a `DRAFT` test (with optional inline sections & questions) | `201`, `400`, `401`, `403`, `409` |
| `GET` | `/api/v1/tests` | `ADMIN`, `FACULTY` | List & filter tests (`keyword`, `subject`, `status`, pagination) | `200`, `400`, `401`, `403` |
| `GET` | `/api/v1/tests/{id}` | `ADMIN`, `FACULTY` | Get full test details with sections & mapped questions | `200`, `401`, `403`, `404` |
| `PUT` | `/api/v1/tests/{id}` | `ADMIN`, `FACULTY` | Update a `DRAFT` test's metadata, schedule, or settings | `200`, `400`, `401`, `403`, `404`, `409` |
| `DELETE` | `/api/v1/tests/{id}` | `ADMIN`, `FACULTY` | Delete a `DRAFT` test safely | `204`, `400`, `401`, `403`, `404` |
| `POST` | `/api/v1/tests/{id}/sections` | `ADMIN`, `FACULTY` | Add a section to a `DRAFT` test | `201`, `400`, `401`, `403`, `404`, `409` |
| `PUT` | `/api/v1/tests/{id}/sections/{sectionId}` | `ADMIN`, `FACULTY` | Update a section in a `DRAFT` test | `200`, `400`, `401`, `403`, `404`, `409` |
| `DELETE` | `/api/v1/tests/{id}/sections/{sectionId}` | `ADMIN`, `FACULTY` | Remove a section from a `DRAFT` test | `200`, `400`, `401`, `403`, `404` |
| `POST` | `/api/v1/tests/{id}/sections/{sectionId}/questions` | `ADMIN`, `FACULTY` | Map specific active questions into a section | `200`, `400`, `401`, `403`, `404`, `409` |
| `POST` | `/api/v1/tests/{id}/sections/{sectionId}/questions/by-filter` | `ADMIN`, `FACULTY` | Auto-select active questions by filter into a section | `200`, `400`, `401`, `403`, `404` |
| `DELETE` | `/api/v1/tests/{id}/questions/{testQuestionId}` | `ADMIN`, `FACULTY` | Remove a mapped question from a `DRAFT` test | `200`, `400`, `401`, `403`, `404` |
| `POST` | `/api/v1/tests/{id}/publish` | `ADMIN`, `FACULTY` | Validate sections/marks/schedule and publish (`DRAFT -> PUBLISHED`) | `200`, `400`, `401`, `403`, `404` |
| `POST` | `/api/v1/tests/{id}/close` | `ADMIN`, `FACULTY` | Close an active test (`PUBLISHED -> CLOSED`) | `200`, `400`, `401`, `403`, `404` |

## Phase 6: Examination Assignment (`/api/v1/tests`)
| Method | Endpoint | Access | Description | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/tests/{id}/assign` | `ADMIN`, `FACULTY` | Assign a `PUBLISHED` test to batch(es) and/or student(s) | `201`, `400`, `401`, `403`, `404`, `409` |
| `GET` | `/api/v1/tests/{id}/assignments` | `ADMIN`, `FACULTY` | View all batch and student assignments for a test | `200`, `401`, `403`, `404` |
| `GET` | `/api/v1/tests/assignments/student/{studentId}` | `ADMIN`, `FACULTY` | View all direct and batch assignments for a student | `200`, `401`, `403`, `404` |
| `DELETE` | `/api/v1/tests/{id}/assignments/{assignmentId}` | `ADMIN`, `FACULTY` | Remove an assignment if no attempt has been started | `204`, `400`, `401`, `403`, `404` |
| `GET` | `/api/v1/tests/assigned` | `STUDENT` | List `PUBLISHED` tests assigned to the current student within their active window | `200`, `401`, `403` |

## Phase 7: Examination Attempt Management (`/api/v1/tests/{testId}/start`, `/api/v1/attempts`)
- **State lifecycle:** `IN_PROGRESS` -> `SUBMITTED` / `AUTO_SUBMITTED` -> `EVALUATED`.
- **Timer & Randomization:** `startedAt` and `expiresAt = min(now + durationMinutes, test.endTime)` are computed on the server. When `randomizeQuestions` or `randomizeOptions` is enabled, the generated order is persisted in `attempt.question_order_json` so page refreshes keep the exact same order.
- **Security (NFR-P4 & IDOR):** `STUDENT` users can access only their own attempts; `isCorrect` and `explanation` are never returned. Expired `IN_PROGRESS` attempts transition to `AUTO_SUBMITTED` when accessed.

| Method | Endpoint | Access | Description | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/tests/{testId}/start` | `STUDENT` | Start a new timed attempt for an assigned active `PUBLISHED` test | `200`, `400`, `401`, `403`, `404`, `409` |
| `GET` | `/api/v1/attempts/{attemptId}` | `STUDENT` (owner), `ADMIN`, `FACULTY` | Retrieve attempt metadata, counts, server timer, and questions (if `IN_PROGRESS`) | `200`, `401`, `403`, `404` |
| `GET` | `/api/v1/attempts/{attemptId}/questions` | `STUDENT` (owner), `ADMIN`, `FACULTY` | Retrieve all questions in persisted attempt order with saved/review state | `200`, `400`, `401`, `403`, `404` |
| `GET` | `/api/v1/attempts/{attemptId}/questions/{questionId}` | `STUDENT` (owner), `ADMIN`, `FACULTY` | Retrieve one question (`questionId` = `testQuestionId`) with `previousTestQuestionId` / `nextTestQuestionId` | `200`, `400`, `401`, `403`, `404` |
| `GET` | `/api/v1/attempts/{attemptId}/sections` | `STUDENT` (owner), `ADMIN`, `FACULTY` | Retrieve section-grouped questions for an active attempt | `200`, `400`, `401`, `403`, `404` |
| `GET` | `/api/v1/attempts/{attemptId}/timer` | `STUDENT` (owner), `ADMIN`, `FACULTY` | Retrieve authoritative server time, `remainingSeconds`, and expiry status | `200`, `401`, `403`, `404` |
| `PUT` | `/api/v1/attempts/{attemptId}/questions/{questionId}/review` | `STUDENT` (owner) | Mark a question (`testQuestionId`) for review | `200`, `400`, `401`, `403`, `404` |
| `DELETE` | `/api/v1/attempts/{attemptId}/questions/{questionId}/review` | `STUDENT` (owner) | Remove mark-for-review flag from a question | `200`, `400`, `401`, `403`, `404` |

## Phase 8: Autosave, Resume & Attempt History (`/api/v1/attempts`)
- **Immediate Save & 30-Second Batch Autosave:** `PUT /api/v1/attempts/{attemptId}/answers` accepts one or multiple `AnswerSubmissionItem` entries, validates `testQuestionId`, option ownership, and `MCQ`/`TRUE_FALSE`/`MULTI_SELECT` selection rules, upserts idempotently into `attempt_answer` (no duplicates), updates `attempt.last_saved_at`, and rejects expired/submitted attempts (`400`) or non-owners (`403`). Passing an empty `selectedOptionIds` clears the saved answer.

| Method | Endpoint | Access | Description | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| `PUT` | `/api/v1/attempts/{attemptId}/answers` | `STUDENT` (owner) | Save or batch-autosave answers (`MCQ`, `MULTI_SELECT`, `TRUE_FALSE`) and optional review flags | `200`, `400`, `401`, `403`, `404` |
| `GET` | `/api/v1/attempts/{attemptId}/resume` | `STUDENT` (owner) | Resume an active attempt with all saved selections, review flags, `lastSavedAt`, and remaining server seconds | `200`, `400`, `401`, `403`, `404` |
| `GET` | `/api/v1/attempts/history` | `STUDENT` | View the logged-in student's attempt history without exposing answer keys | `200`, `401`, `403` |

## Phase 9: Manual & Automatic Submission (`/api/v1/attempts`)
- **Manual Submission (`POST /api/v1/attempts/{attemptId}/submit`):** Acquires a `PESSIMISTIC_WRITE` row lock (`SELECT ... FOR UPDATE`), verifies JWT student ownership (`403`), rejects duplicate submissions (`409 Conflict`), transitions active expired attempts to `AUTO_SUBMITTED` in an isolated `REQUIRES_NEW` transaction (`400 Bad Request`), and otherwise marks `SUBMITTED` with server `submittedAt`.
- **Background Auto-Submit Scheduler (`AttemptAutoSubmitScheduler`):** Runs every `app.attempt.auto-submit-fixed-delay-ms` (default `15000 ms`) in batches of `app.attempt.auto-submit-batch-size` (default `50`), transitioning `IN_PROGRESS` attempts whose `expires_at <= now` to `AUTO_SUBMITTED` safely.

| Method | Endpoint | Access | Description | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/attempts/{attemptId}/submit` | `STUDENT` (owner) | Submit an active attempt manually (prevents duplicate/late submission; omits answer keys) | `200`, `400`, `401`, `403`, `404`, `409` |

## Phase 10: Evaluation & Negative Marking (`/api/v1`)
- **Scoring Strategies (`ScoringStrategy`):**
  - `StandardScoringStrategy` (when `negativeMarkingEnabled = false`): awards full `TestQuestion.marks` for correct answers, `0.00` for incorrect or unanswered items.
  - `NegativeMarkingStrategy` (when `negativeMarkingEnabled = true`): awards full `TestQuestion.marks` for correct answers, deducts `-TestQuestion.negativeMarks` for incorrect answers, and awards `0.00` for unanswered items. Negative marks are validated to be `0 <= negativeMarks <= marks`.
- **Question Evaluation Rules (`QuestionEvaluator`):**
  - `MCQ` & `TRUE_FALSE`: exact match against the single correct option ID.
  - `MULTI_SELECT`: exact set match against all correct option IDs (partial selections are marked incorrect).
- **Bulk Evaluation:** Uses `CompletableFuture` on a bounded `ThreadPoolTaskExecutor` (`evaluationTaskExecutor`: core `4`, max `8`, queue `200`), running each attempt in its own pessimistic-locked transaction so individual failures never discard other evaluations.
- **Authorization:** `ADMIN` can evaluate any test; `FACULTY` can evaluate only tests they created (`403` otherwise); `STUDENT` is forbidden (`403`).

| Method | Endpoint | Access | Description | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/attempts/{attemptId}/evaluate` | `ADMIN`, owning `FACULTY` | Evaluate a `SUBMITTED` or `AUTO_SUBMITTED` attempt and persist `Result` (`EVALUATED`) | `200`, `400`, `401`, `403`, `404`, `409` |
| `POST` | `/api/v1/tests/{testId}/evaluate` | `ADMIN`, owning `FACULTY` | Bulk evaluate all pending `SUBMITTED`/`AUTO_SUBMITTED` attempts for a test asynchronously | `200`, `401`, `403`, `404` |

## Phase 11: Results Management & Publishing (`/api/v1`)
- **Staff Visibility:** `ADMIN` sees all results; `FACULTY` sees only results belonging to tests they created (`403` on other faculty tests).
- **Publishing (`POST /api/v1/tests/{testId}/results/publish`):** Transactional; requires at least one evaluated result, rejects if any result is `PENDING`/`FAILED` (`400`) or already published (`409`), sets `published=true` & `publishedAt` on both `result` and `test`.
- **Student Visibility & Answer Reviews:** Unpublished results are strictly hidden from `/results/my` and rejected (`403`) on detail endpoints. Once published, owning students can view scores and question-wise answer reviews (selected options, correct options, marks awarded, and explanation). Non-owners receive `403`.

| Method | Endpoint | Access | Description | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/results` | `ADMIN`, `FACULTY` | Search & filter results (`testId`, `studentId`, `batchId`, `passed`, `published`, pagination) | `200`, `400`, `401`, `403` |
| `GET` | `/api/v1/tests/{testId}/results` | `ADMIN`, owning `FACULTY` | Paginated results for a specific test (`batchId`, `passed`, `published` filters) | `200`, `400`, `401`, `403`, `404` |
| `GET` | `/api/v1/results/{resultId}` | `ADMIN`, owning `FACULTY` | Detailed result with question-wise evaluation & explanations | `200`, `401`, `403`, `404` |
| `POST` | `/api/v1/tests/{testId}/results/publish` | `ADMIN`, owning `FACULTY` | Publish evaluated results for a test | `200`, `400`, `401`, `403`, `404`, `409` |
| `GET` | `/api/v1/results/my` | `STUDENT` | List logged-in student's published results (paginated) | `200`, `401`, `403` |
| `GET` | `/api/v1/results/my/{resultId}` | `STUDENT` (owner) | View published result & post-publication answer review | `200`, `401`, `403`, `404` |
| `GET` | `/api/v1/results/my/attempt/{attemptId}` | `STUDENT` (owner) | View published result & review by `attemptId` | `200`, `401`, `403`, `404` |

## Phase 12: Analytics & CSV Export (`/api/v1/tests/{testId}/analytics`)
- **Authorization & Privacy:** All endpoints under `/api/v1/tests/{testId}/analytics/**` require `ADMIN` or the `FACULTY` who created the test (`TestAccessValidator` -> `403` for other faculty or `STUDENT`). CSV files omit passwords, JWTs, emails/phones, and correct answers.
- **`ResultReport` (Builder Pattern):** Immutable analytics report combining test metadata, pass/fail counts, `passPercentage`, `averageMarks`, `highestMarks`, `lowestMarks`, ranked toppers (`1, 1, 3` standard competition ranking on tied `obtainedMarks`), section performance, and `generatedAt`. Handles 0-result tests safely with `0.00` values.
- **Formulas (`BigDecimal` HALF_UP to 2 decimals):**
  - `Pass Percentage = (passedCount / totalEvaluatedStudents) * 100`
  - `Section Performance (%) = (averageObtainedMarks / sectionMaxMarks) * 100`
  - `Difficulty Index (%) = (correctCount / validResponses) * 100` (computed only from evaluated answered items where `is_correct IS NOT NULL`; returns `0.00` and `NO_RESPONSES` when `validResponses == 0`; `>= 70%` = `EASY`, `40–69.99%` = `MEDIUM`, `< 40%` = `HARD`).
- **CSV Downloads:** UTF-8 encoded with `Content-Type: text/csv;charset=UTF-8`, `Content-Disposition: attachment; filename="test-<id>-<slug>-<type>.csv"`, and RFC 4180 escaping for commas, quotes, and newlines.

| Method | Endpoint | Access | Description | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/tests/{testId}/analytics` | `ADMIN`, owning `FACULTY` | Full immutable `ResultReport` summary for a test | `200`, `401`, `403`, `404` |
| `GET` | `/api/v1/tests/{testId}/analytics/toppers` | `ADMIN`, owning `FACULTY` | Paginated ranked topper list (handles tied scores cleanly) | `200`, `401`, `403`, `404` |
| `GET` | `/api/v1/tests/{testId}/analytics/sections` | `ADMIN`, owning `FACULTY` | Section-wise average, highest, lowest marks & percentage | `200`, `401`, `403`, `404` |
| `GET` | `/api/v1/tests/{testId}/analytics/questions` | `ADMIN`, owning `FACULTY` | Question difficulty index analysis (omits correct options/answers) | `200`, `401`, `403`, `404` |
| `GET` | `/api/v1/tests/{testId}/analytics/export/results` | `ADMIN`, owning `FACULTY` | Download student-wise test results as UTF-8 CSV | `200`, `401`, `403`, `404` |
| `GET` | `/api/v1/tests/{testId}/analytics/export/toppers` | `ADMIN`, owning `FACULTY` | Download ranked topper list as UTF-8 CSV | `200`, `401`, `403`, `404` |
| `GET` | `/api/v1/tests/{testId}/analytics/export/questions` | `ADMIN`, owning `FACULTY` | Download question difficulty analysis as UTF-8 CSV | `200`, `401`, `403`, `404` |
| `GET` | `/api/v1/tests/{testId}/analytics/export/sections` | `ADMIN`, owning `FACULTY` | Download section-wise performance summary as UTF-8 CSV | `200`, `401`, `403`, `404` |

### Sample CSV Output (`export/questions`)
```csv
Test Question ID,Question ID,Question Title,Question Type,Configured Difficulty,Valid Responses,Correct Count,Difficulty Index (%),Interpretation
9,9,"P12 Core, Java ""Q1""",MCQ,EASY,3,3,100.00,EASY
11,11,P12 Unanswered Q3,MCQ,HARD,0,0,0.00,NO_RESPONSES
```

## Phase 13: Security Hardening & Protections
- **JWT Claim Verification:** `JwtService` validates HMAC-SHA256 signature, expiration, `subject`, `uid` match, `role` match, `tokenVersion` (`tv`), and `enabled=true`.
- **Security Headers & CORS:** API responses include `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: no-referrer`, `Cache-Control: no-cache, no-store, max-age=0, must-revalidate`, `Content-Security-Policy: default-src 'none'; frame-ancestors 'none'`, and `Permissions-Policy` (without breaking Swagger UI HTML/JS). Wildcard `*` CORS origins are rejected at startup when credentials are allowed.
- **Cross-Faculty & Student IDOR Protection:** `ADMIN` has full access; `FACULTY` can view/manage only tests, assignments, attempts, results, and analytics they own (and modify/delete only questions they created); `STUDENT` can access only their own profile, assigned exams, attempts, and published results.
- **Password Change Confirmation:** `POST /api/v1/auth/change-password` supports optional `confirmNewPassword` matching validation while rejecting reuse of the current password and invalidating prior JWTs.
- **Lightweight Rate Limiting:** `AuthRateLimitFilter` limits `POST /api/v1/auth/login`, `/register`, and `/change-password` per client IP (`app.security.rate-limit.max-requests`, default `30` per `60s`), returning HTTP `429 Too Many Requests` with `Retry-After`. *Note: In-memory per-instance rate limiting suits single-node/academic deployments; multi-instance production clusters require a distributed Redis/API-gateway rate limiter.*

## Phase 14: Verification & Concurrency Guarantees
- **Concurrent Answer Autosave (`PUT /api/v1/attempts/{attemptId}/answers`):** Expiry validation and `REQUIRES_NEW` auto-submission occur before acquiring `PESSIMISTIC_WRITE` via `findByIdForUpdate` inside a dedicated `TransactionTemplate` block, preventing deadlocks while serializing concurrent answer saves against `uk_attempt_answer_unique`.
- **Query Scaling:** Analytics endpoints batch-fetch evaluated results and answers in bounded queries (`<= 6` SQL statements verified via Hibernate Statistics across 10 evaluated students) rather than per-student N+1 queries.

## Phase 15: Swagger/OpenAPI, Standard Error Responses & CSV Downloads
- **OpenAPI & Swagger UI:** `OpenApiConfig` configures `bearerAuth` (`type: http`, `scheme: bearer`, `bearerFormat: JWT`) with local server `http://localhost:8080`. Public `/api/v1/auth/register` and `/api/v1/auth/login` override global security with `@SecurityRequirements` (`[]`), allowing unauthenticated testing while protected endpoints enforce Bearer JWT.
- **CSV Export Downloads (`AnalyticsController`):**
  - Endpoints: `GET /api/v1/tests/{testId}/analytics/export/{results|toppers|questions|sections}`.
  - Headers: `Content-Type: text/csv;charset=UTF-8`, `Content-Disposition: attachment; filename="test-<id>-<slug>-<type>.csv"`.
  - Swagger Schema: `text/csv` with `type: string`, `format: binary`.
  - Access: `ADMIN` (any test) or creating `FACULTY` only (`403` for non-owners and `STUDENT`).

### Standard JSON Envelope & GlobalExceptionHandler Error Mapping
Every error response (except malformed binary downloads) returns `ApiResponse`:
```json
{
  "success": false,
  "message": "Descriptive, non-sensitive error message",
  "data": null,
  "timestamp": "2026-12-17T01:00:00Z"
}
```
Validation errors (`MethodArgumentNotValidException`) populate `data` with `{ "field": "message" }`.

| Status Code | Meaning | Actual Backend Triggers |
| :--- | :--- | :--- |
| `200 OK` | Request succeeded | Standard reads, updates, submissions, evaluations, publishing, analytics, CSV downloads |
| `201 Created` | Resource created | Registration, admin user/batch provisioning, question/test creation, section creation, assignment |
| `400 Bad Request` | Validation or business rule error | DTO `@Valid` failures, `BadRequestException`, `ConstraintViolationException`, malformed JSON, missing/invalid parameters |
| `401 Unauthorized` | Authentication failure | Missing, malformed, expired, disabled, or `tokenVersion`-revoked JWT; bad email/password |
| `403 Forbidden` | Authorization / ownership block | Disabled login (`DisabledException`), insufficient role (`AccessDeniedException`), cross-faculty / IDOR / unpublished-result `ForbiddenOperationException` |
| `404 Not Found` | Resource missing | `ResourceNotFoundException` (user, batch, question, test, section, assignment, attempt, result) |
| `409 Conflict` | Duplicate or locking conflict | `DuplicateResourceException`, DB unique constraint (`DataIntegrityViolationException`), concurrent write (`OptimisticLockingFailureException`) |
| `413 Payload Too Large` | File upload limit exceeded | `MaxUploadSizeExceededException` on question CSV bulk import |
| `415 Unsupported Media Type` | Wrong request `Content-Type` | `HttpMediaTypeNotSupportedException` (e.g., non-multipart upload to `/import` or non-JSON body) |
| `429 Too Many Requests` | Auth rate limit exceeded | `AuthRateLimitFilter` on `/auth/login`, `/register`, `/change-password` (`Retry-After` header included) |
| `500 Internal Server Error` | Unhandled server error | Generic catch-all returning static message without exposing stack traces, SQL, or secrets |





