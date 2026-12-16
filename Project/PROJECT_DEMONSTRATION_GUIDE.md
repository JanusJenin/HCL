# Project Demonstration Guide — JFS-03: Online Examination & Assessment Platform

## 1. Project Introduction
**JFS-03 – Online Examination & Assessment Platform** is a full-stack web application designed for academic institutions to conduct secure, timed online examinations. Built with a modular **Java 21 / Spring Boot 3.4.2** REST API backend, a **MySQL (`exam_platform`)** relational database managed via **Flyway**, and a responsive **React 18 / Vite** single-page frontend, the platform automates every stage from question bank management to evaluation, result publication, and analytical reporting.

---

## 2. Problem Statement
Traditional paper-based and ad-hoc online examination systems suffer from major operational and academic integrity issues:
- **Manual Scheduling & Logistics:** Distributing papers, managing student cohorts, and tracking test eligibility manually is slow and error-prone.
- **Timer & Connection Fragility:** Client-only timers can be manipulated, and network drops during an examination often cause lost student answers.
- **Delayed Grading & Reporting:** Manual correction delays feedback and makes section-wise performance or question difficulty analysis difficult to compute consistently.
- **Security & Answer Leakage Risks:** Weak access controls can allow students to inspect unpublished results, access answer keys before submission, or view other students' attempts (IDOR vulnerabilities).

---

## 3. Project Objectives
1. Build a role-separated academic assessment platform supporting **Admin**, **Faculty**, and **Student** workflows.
2. Provide structured **Question Bank** management (`MCQ`, `MULTI_SELECT`, `TRUE_FALSE`) including **CSV bulk import**.
3. Support multi-section **Test Creation**, configurable marks and negative marking, question/option randomization, and batch/student **Assignments**.
4. Deliver a distraction-free **Timed Examination Engine** with server-authoritative deadlines, **30-second periodic & immediate autosave**, seamless **resume**, and background **auto-submission** on expiry.
5. Automate objective scoring using the **Strategy Pattern** and `CompletableFuture` **bulk evaluation**.
6. Provide faculty-controlled **Result Publishing**, **Question Difficulty & Section Analytics**, and downloadable **UTF-8 CSV Reports**.

---

## 4. Technology Stack
- **Java 21:** Core backend language utilizing modern features including `record` DTOs, `sealed interface Question`, and pattern-matching `switch` expressions in `QuestionEvaluator`.
- **Spring Boot 3.4.2:** Powers the modular backend architecture, dependency injection, embedded Tomcat server (`8080`), Actuator health checks (`/actuator/health`), and validation (`Bean Validation`).
- **Spring Security:** Enforces stateless request authentication, BCrypt password verification, security response headers (`Cache-Control: no-store`, `X-Content-Type-Options`, `X-Frame-Options: DENY`), CORS restrictions, auth rate limiting, and method-level RBAC (`@PreAuthorize`).
- **JWT (JSON Web Tokens — JJWT):** Stateless HMAC-SHA256 Bearer tokens carrying user ID, role, expiration, and `tokenVersion` claims for instant revocation upon logout or password change.
- **MySQL (`exam_platform`):** Relational database storing all 16 domain tables (users, roles, batches, questions, tests, sections, attempts, answers, and results) with foreign keys and unique constraints.
- **Flyway (`V1`–`V4`):** Version-controlled SQL schema migrations validated cleanly by Hibernate (`ddl-auto: validate`) at startup.
- **React 18.3.1 & Vite 5.4.21:** Modern component-based frontend UI on port `5173` with React Router DOM v6 protected routes and Lucide React icons.
- **Axios:** Centralized HTTP client attaching JWT Bearer headers, handling `401 Unauthorized` session expiration globally, and fetching CSV report blobs.
- **Swagger / OpenAPI (`springdoc-openapi 2.8.6`):** Interactive API explorer at `http://localhost:8080/swagger-ui/index.html` and OpenAPI JSON at `/v3/api-docs` with Bearer JWT authorization.

---

## 5. System Architecture
The platform follows a decoupled **Client–REST API–Database** architecture:
1. **React Frontend (`http://localhost:5173`):** Renders role-specific views, validates forms, stores the active JWT in browser `sessionStorage`, and communicates exclusively over JSON and CSV REST endpoints via Axios (`VITE_API_BASE_URL`).
2. **Spring Boot REST Backend (`http://localhost:8080`):** Every protected request passes through `ApiSecurityHeadersFilter`, `AuthRateLimitFilter`, `JwtAuthenticationFilter`, and Spring Security authorization before reaching `@RestController` endpoints, `@Service` transaction boundaries, and Spring Data JPA repositories. Responses follow a consistent `ApiResponse<T>` envelope.
3. **MySQL Database (`localhost:3306/exam_platform`):** Persists transactional state safely using pessimistic locking (`PESSIMISTIC_WRITE`) for submission races and database constraints (`uk_user_email`, `uk_result_attempt_id`) to prevent duplicate records.

---

## 6. Application Modules
1. **Authentication & User Management:** Public student registration, JWT login, logout token invalidation, password changes, self-service profile editing, and Admin user/batch administration.
2. **Question Bank Management:** CRUD for `MCQ`, `MULTI_SELECT`, and `TRUE_FALSE` questions, keyword/difficulty/subject/tag filters, and 12-column CSV bulk import.
3. **Test Creation & Scheduling:** Draft test metadata, start/end availability windows, duration, passing marks, negative marking flag, section management, Question Bank mapping, and `DRAFT -> PUBLISHED -> CLOSED` lifecycle.
4. **Examination Assignment:** Assign published examinations to entire batches or selected individual students and list active-window exams for candidates.
5. **Attempt Management:** Exam eligibility & window checks, attempt creation, persisted per-attempt question/option randomization order, section & question navigation, and mark-for-review flags.
6. **Autosave & Resume:** Immediate and 30-second periodic dirty-only answer persistence (`PUT /api/v1/attempts/{attemptId}/answers`) and state restoration on refresh/re-entry (`GET /resume`).
7. **Automatic Submission:** Lock-safe manual submission (`POST /submit`) plus background `@Scheduled` expiry sweeps transitioning overdue `IN_PROGRESS` attempts to `AUTO_SUBMITTED`.
8. **Evaluation & Negative Marking:** `ScoringStrategy` (`StandardScoringStrategy` & `NegativeMarkingStrategy`), `BigDecimal` precision, `QuestionEvaluator`, and bounded `CompletableFuture` bulk evaluation.
9. **Results Management & Publishing:** Faculty result filtering, question-wise answer review, transactional result publishing (`POST /tests/{testId}/results/publish`), and student published-only result views.
10. **Analytics & CSV Export:** Immutable `ResultReport` Builder summaries, section analytics, tied topper rankings, question difficulty index, and RFC 4180 UTF-8 CSV file downloads.

---

## 7. User Roles & Responsibilities
- **ADMIN:** Manages institutional batches (`/admin/batches`), creates/updates/enables/disables Admin, Faculty, and Student accounts (`/admin/users`), and holds platform-wide oversight.
- **FACULTY:** Builds and imports Question Bank items (`/faculty/questions`), designs & schedules exams (`/faculty/tests`), assigns tests to batches/students, evaluates attempts, publishes results (`/faculty/results`), and inspects analytics & CSV exports (`/faculty/analytics/:testId`). Restricted to owning tests (unless Admin).
- **STUDENT:** Views active assigned tests (`/student`), attempts timed exams in a distraction-free workspace (`/student/exam/:attemptId`), checks attempt statuses (`/student/history`), and reviews officially published scores, correct options, and explanations (`/student/results`).

---

## 8. Live Demonstration Sequence
1. **Login as Admin:** Sign in at `http://localhost:5173/login` and show platform user, batch, and test metrics on `/admin`.
2. **Manage Batches & Users:** Open **Batch Management** and **User Management**; demonstrate searching users and creating/updating a Faculty account or batch. Sign out.
3. **Login as Faculty:** Sign in with Faculty credentials to view `/faculty`.
4. **Create Questions:** Open **Question Bank** (`/faculty/questions`), create a new question (or bulk import `samples/sample_questions.csv`), and filter by type/difficulty.
5. **Create, Edit & Publish a Test:** Open **Examinations** (`/faculty/tests`), create a Draft test, add a section, map questions from the bank, optionally edit draft metadata (`Edit Draft`), and click **Publish Test**.
6. **Assign the Examination:** On the published test page, assign it to an active batch or student. Sign out.
7. **Login as Student:** Sign in as an assigned student (`/student`) and point out the newly assigned test.
8. **Start the Examination:** Click **View Instructions & Start**, confirm exam rules, and enter `/student/exam/:attemptId`.
9. **Demonstrate Timer & Autosave:** Highlight the live countdown timer (`[role="timer"]`), select an answer, toggle **Mark for Review**, observe the question palette and **Saved** indicator (and refresh the browser to prove resume restores saved answers, review flags, and remaining server time).
10. **Submit the Examination:** Click **Submit Exam**, inspect the confirmation summary (Answered / Unanswered / Marked for Review), and confirm submission. Sign out.
11. **Evaluate & Publish Results (Faculty):** Sign back in as Faculty, open the test or **Results & Analytics**, click **Bulk Evaluate**, then **Publish Results**.
12. **Review Analytics & Download CSV:** Open **Analytics & CSV** (`/faculty/analytics/:testId`), inspect pass rate, topper table, section performance, question difficulty index, and download **Results CSV**. Sign out.
13. **View Published Result (Student):** Sign in as Student, open **Published Results** (`/student/results`), click **View Review**, and show obtained marks, percentage, `PASSED` badge, correct-answer highlights, and explanations.

---

## 9. Important Technical Explanations (For Q&A / Viva)
- **JWT Authentication:** Upon valid login, the backend signs a stateless HMAC-SHA256 JWT containing user ID (`uid`), `role`, and `tokenVersion` (`tv`). The frontend sends `Authorization: Bearer <token>` on API calls; `JwtAuthenticationFilter` validates signature, expiry, `enabled`, and `tokenVersion` against the database on each request.
- **Role-Based Access Control (RBAC) & IDOR Protection:** Spring Security `@PreAuthorize` checks role permissions (`ADMIN`, `FACULTY`, `STUDENT`), while service-layer validators verify ownership so faculty only edit/view their own tests and students only view their own attempts and published results.
- **Password Hashing:** Passwords are never stored or returned in plain text; `BCryptPasswordEncoder(10)` hashes passwords with per-user salts before persistence.
- **Negative Marking:** Implemented using the **Strategy Pattern** (`ScoringStrategy` interface with `StandardScoringStrategy` and `NegativeMarkingStrategy`). Unanswered questions receive `0.00`, correct answers receive full marks, and incorrect answers deduct configured `negativeMarks` when enabled, calculated with `BigDecimal` to avoid floating-point errors.
- **Autosave:** Students can save individual questions immediately or rely on the 30-second background interval, which tracks dirty (`changed`) question IDs in a ref and performs idempotent upserts into `attempt_answer` without creating duplicate rows.
- **Server-Side Timer:** Exam deadlines (`expires_at = min(started_at + duration, test.end_time)`) are calculated on the server. The frontend syncs with `/timer` periodically and on window focus; overdue saves or submits are rejected server-side even before the background scheduler runs.
- **Random Question & Option Order:** When an attempt starts (`startAttempt`), randomized question and option ID order is generated once and persisted as `question_order_json` on the attempt so page refreshes preserve identical ordering.
- **Database Migrations (Flyway):** Schema evolution is automated cleanly across `V1` (core tables), `V2` (seed roles), `V3` (test instructions), and `V4` (individual student assignments), verified against JPA entities by `ddl-auto: validate`.
- **Evaluation Logic:** Uses Java 21 pattern matching on the sealed `Question` domain (`Mcq`, `MultiSelect` exact-set match, `TrueFalse`) and executes bulk evaluations concurrently across bounded threads via `CompletableFuture`.
- **Analytics:** Aggregates evaluated attempts with Java Streams & `BigDecimal`, builds an immutable `ResultReport` using the Builder pattern, computes Difficulty Index as `(correctCount / validResponses) * 100`, and exports RFC 4180 escaped UTF-8 CSV streams.
- **REST APIs:** Follow versioned resource naming (`/api/v1/...`), JSON `ApiResponse<T>` envelopes, Bean Validation `400` field details, and interactive Swagger UI documentation.

---

## 10. Known Limitations
- **Single-Node Rate Limiting:** Authentication rate limiting uses an in-memory per-IP bucket; clustered production deployments should replace or front this with a distributed Redis or API gateway rate limiter.
- **Local HTTP Development Mode:** Local verification runs over HTTP (`localhost:8080` and `localhost:5173`); production deployment requires HTTPS/TLS termination at a reverse proxy or load balancer.
- **External Large-Scale Load Testing:** Functional concurrency (such as concurrent answer saves and submission locking) has been tested via automated multi-threaded tests, whereas large external multi-hundred-user stress/load testing has not been performed.
