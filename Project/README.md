# JFS-03 – Online Examination & Assessment Platform

A production-structured **Java 21 + Spring Boot 3.4.2 + MySQL + React 18 + Vite** platform for managing users, academic batches, question banks, scheduled examinations, batch/student test assignments, timed student attempts with autosave/resume and server-enforced automatic submission, automated evaluation (with negative marking), transactional result publishing, analytics reporting, and UTF-8 CSV exports.

## Problem Statement & Objectives
Traditional paper-based and loosely secured online assessments suffer from manual exam logistics, client-tamperable timers, lost answers during connectivity glitches, delayed grading, and risks of unauthorized answer-key or result exposure.

**Main Objectives:**
- Enforce role-separated workflows for **Admin**, **Faculty**, and **Student** accounts via stateless JWT authentication and BCrypt password hashing.
- Support structured Question Bank authoring (`MCQ`, `MULTI_SELECT`, `TRUE_FALSE`) with CSV bulk import and randomized test delivery.
- Guarantee examination integrity using server-authoritative timers, dirty-only 30-second & immediate autosave, seamless attempt resume, and lock-safe / scheduled auto-submission.
- Automate objective scoring (`ScoringStrategy` with optional negative marking), bulk `CompletableFuture` evaluation, faculty-controlled result publishing, and downloadable analytics CSV reports.

## Main Features
- **Authentication & RBAC:** Stateless HMAC-SHA256 JWT authentication, BCrypt password hashing, token-version logout and password-change invalidation, per-IP rate limiting on auth POST routes, and strict `ADMIN`, `FACULTY`, and `STUDENT` authorization.
- **Question Bank:** Java 21 sealed `Question` domain hierarchy (`Mcq`, `MultiSelect`, `TrueFalse`), `QuestionFactory`, CRUD, filtering, tag management, and 12-column CSV bulk import (`samples/sample_questions.csv`).
- **Tests & Assignments:** Multi-section examinations, question-bank filter auto-selection, schedule & marks validation, `DRAFT -> PUBLISHED -> CLOSED` lifecycle, and batch/individual student assignments.
- **Timed Attempts, Autosave & Auto-Submit:** Persisted question/option randomization order, server-authoritative timers, immediate & batched autosave (`PUT /api/v1/attempts/{attemptId}/answers`), seamless resume, lock-safe manual submit, and background `@Scheduled` auto-submission.
- **Evaluation, Publishing & Analytics:** Strategy-based scoring (`StandardScoringStrategy`, `NegativeMarkingStrategy`), `CompletableFuture` bulk evaluation, transactional result publishing, post-publication student reviews, immutable `ResultReport` Builder analytics, question difficulty index, and RFC 4180 UTF-8 CSV exports.

## Tech Stack & Prerequisites
- **Java:** JDK 21
- **Maven:** Apache Maven 3.9+
- **Database:** MySQL 8+ (local database `exam_platform`)
- **Framework:** Spring Boot 3.4.2 (`Web`, `Data JPA`, `Validation`, `Security`, `Actuator`, `Mail`)
- **Database Migrations:** Flyway (`V1`–`V4`)
- **API Docs:** Springdoc OpenAPI (`2.8.6`) / Swagger UI
- **Testing:** JUnit 5, Mockito, Spring Boot Test, Spring Security Test, MockMvc, H2 (`MODE=MySQL` test profile); Vitest + React Testing Library + `jsdom` (frontend)

## Roles & Permissions
| Role | Core Capabilities | Access Restrictions |
| :--- | :--- | :--- |
| **ADMIN** | Create/update/enable/disable all user accounts, manage academic batches, inspect/manage platform tests & analytics | Cannot attend or submit student examination attempts |
| **FACULTY** | Author & CSV-import questions, create/edit/publish/close tests, assign tests, evaluate & publish results, view analytics & export CSVs | Scoped strictly to own created tests; blocked from `/api/v1/admin/**` (`403`) |
| **STUDENT** | Register/login, attend assigned exams in active windows, save/resume/submit attempts, view published scores & answer reviews | Blocked from question bank, evaluation, analytics, other students' attempts/results, and unpublished scores |

## Architecture Overview & Project Structure (`com.janus.exam` + `frontend/`)
- `config` — OpenAPI (`OpenApiConfig` with `bearerAuth`) and JWT configuration (`JwtProperties`)
- `common` — Standard `ApiResponse<T>` envelope and hardened `GlobalExceptionHandler`
- `security` — `SecurityConfig` (headers, non-wildcard CORS, stateless filter chain), `JwtService` (`uid`/`role`/`tv` checks), `JwtAuthenticationFilter`, `ApiSecurityHeadersFilter`, `AuthRateLimitFilter`, `UserPrincipal`, JSON 401/403 handlers
- `auth` — Student registration, login, token-version logout, password change (`confirmNewPassword` check), optional env-driven admin bootstrap
- `user` — `app_user`, `role`, `batch`, `student`, `faculty` entities, profiles, batch & admin user management
- `question` — Sealed `Question` model (`Mcq`, `MultiSelect`, `TrueFalse`), `QuestionFactory`, CRUD, dynamic search/filtering, tag management, CSV bulk import, and student-safe DTOs
- `test` — Examination creation, scheduling, sections, Question Bank mapping, `DRAFT -> PUBLISHED -> CLOSED` lifecycle, `TestAccessValidator`, and batch/individual student assignments
- `attempt` — Timed examination start, persisted randomization, navigation, immediate & batched autosave (`PUT /api/v1/attempts/{attemptId}/answers`), resume, history, lock-protected submit, `@Scheduled` auto-submit, server timer, `ScoringStrategy`, `QuestionEvaluator`
- `result` — Single & `CompletableFuture` bulk evaluation, staff result filtering & review, transactional publishing, student `/results/my/**`, immutable `ResultReport` Builder analytics, difficulty index, section metrics, topper rankings, and UTF-8 CSV exports

## Environment & MySQL Setup
1. Ensure MySQL is running locally and accepts connections for database `exam_platform` (`createDatabaseIfNotExist=true` is enabled in `DB_URL`).
2. Copy `.env.example` to `.env` (`.env` is gitignored — never commit real credentials) and set:
   - `DB_URL` (e.g., `jdbc:mysql://localhost:3306/exam_platform?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`)
   - `DB_USERNAME`
   - `DB_PASSWORD`
   - `JWT_SECRET` (Base64-encoded random 256-bit / 32+ byte secret)
   - `CORS_ALLOWED_ORIGINS` (explicit allowed origins, e.g. `http://localhost:3000,http://localhost:5173`; wildcard `*` is rejected)
3. Flyway automatically applies `V1`–`V4` migrations on startup (`ddl-auto: validate`).

## Run & Test Commands (PowerShell)
```powershell
# Run all unit and integration tests (44 tests)
mvn clean test

# Build and verify full package JAR
mvn clean package

# Run the application on port 8080 (automatically loads .env)
mvn spring-boot:run
```

## Swagger UI, OpenAPI & Health Check
- Swagger UI: `http://localhost:8080/swagger-ui.html` (redirects to `/swagger-ui/index.html`)
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Health Check: `http://localhost:8080/actuator/health`
- Using JWT in Swagger UI: Call `POST /api/v1/auth/login` (public), copy `data.accessToken`, click **Authorize**, and paste the token without typing `Bearer `.

## Security Notes & Local Accounts
- Roles seeded automatically by Flyway: `ADMIN`, `FACULTY`, `STUDENT`.
- Initial `ADMIN` account can be created on first startup by setting temporary `ADMIN_BOOTSTRAP_EMAIL` and `ADMIN_BOOTSTRAP_PASSWORD` environment variables (never store real credentials in repository files).
- Cross-faculty/student IDOR protection restricts faculty to their own tests/analytics/attempts and students to their own active attempts and published results only.
- In-memory rate limiting protects single-node auth endpoints (`429 Too Many Requests`); clustered production deployments should add a distributed Redis/API-gateway limiter and terminate TLS (`HTTPS`) at a reverse proxy.

## React Frontend & Full-Stack Startup (Phases 16–17)
A separate React 18 (`18.3.1`) + Vite (`5.4.21`) frontend resides in [frontend/](frontend/) (`http://localhost:5173`).

1. **Start MySQL** on `localhost:3306` (ensure the local MySQL service is running for database `exam_platform`).
2. **Start Backend** from project root (`http://localhost:8080`, reads root `.env` variables `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS`):
   ```powershell
   mvn spring-boot:run
   ```
3. **Start Frontend** from `frontend/` (`VITE_API_BASE_URL=http://localhost:8080` in `frontend/.env`):
   ```powershell
   cd frontend
   npm install
   npm run dev   # On Windows PowerShell with script execution restricted, use: npm.cmd run dev
   ```
4. **Role Workflows:**
   - **ADMIN** (`/admin`): Dashboard overview, user provisioning/updates/enabling (`/admin/users`), batch management (`/admin/batches`), plus academic/question/test oversight.
   - **FACULTY** (`/faculty`): Question bank CRUD & CSV bulk import (`/faculty/questions`), test creation/draft editing/sections/publishing/assignments (`/faculty/tests`), evaluation & result publishing (`/faculty/results`), and analytics + CSV report downloads (`/faculty/analytics/:testId`).
   - **STUDENT** (`/student`): Self-registration (`/register`) or admin-created login, active assigned exams, distraction-free timed exam attempt (`/student/exam/:attemptId`) with 30s dirty-only autosave and server-enforced submission, attempt history (`/student/history`), and published result reviews (`/student/results`).

See [frontend/README.md](frontend/README.md) for frontend scripts, environment details, and known limitations, [TESTING_GUIDE.md](TESTING_GUIDE.md) for automated and live E2E verification steps, [API_DOCUMENTATION.md](API_DOCUMENTATION.md) for the complete REST API contract, and [PROJECT_DEMONSTRATION_GUIDE.md](PROJECT_DEMONSTRATION_GUIDE.md) for the full project presentation and viva walkthrough.
