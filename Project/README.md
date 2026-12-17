# Online Examination & Assessment Platform

A production-structured **Java 21 + Spring Boot 3.4.2 + MySQL + React 18 + Vite** platform for managing users, academic batches, question banks, scheduled examinations, batch/student test assignments, timed student attempts with autosave/resume and server-enforced automatic submission, automated evaluation (with negative marking), transactional result publishing, analytics reporting, and UTF-8 CSV exports.

## Problem Statement & Objectives
Traditional paper-based and loosely secured online assessments suffer from manual exam logistics, client-tamperable timers, lost answers during connectivity glitches, delayed grading, and risks of unauthorized answer-key or result exposure.

**Main Objectives:**
- Enforce role-separated workflows for **Admin**, **Faculty**, and **Student** accounts via stateless JWT authentication and BCrypt password hashing.
- Support structured Question Bank authoring (`MCQ`, `MULTI_SELECT`, `TRUE_FALSE`) with CSV bulk import and randomized test delivery.
- Guarantee examination integrity using server-authoritative timers, dirty-only 30-second & immediate autosave, seamless attempt resume, and lock-safe / scheduled auto-submission.
- Automate objective scoring (`ScoringStrategy` with optional negative marking), bulk `CompletableFuture` evaluation, faculty-controlled result publishing, and downloadable analytics CSV reports.

## Main Features
- **Authentication & RBAC:** Stateless HMAC-SHA256 JWT authentication, BCrypt password hashing, token-version logout and password-change invalidation, per-IP rate limiting on auth POST routes, public active-batch lookup (`GET /api/v1/auth/batches`) for dynamic Student registration, and strict `ADMIN`, `FACULTY`, and `STUDENT` authorization.
- **Question Bank:** Java 21 sealed `Question` domain hierarchy (`Mcq`, `MultiSelect`, `TrueFalse`), `QuestionFactory`, CRUD, filtering, tag management, and 12-column CSV bulk import (`samples/sample_questions.csv`).
- **Tests & Assignments:** Multi-section examinations, question-bank filter auto-selection, schedule & marks validation, **minimum 10-question enforcement before publishing (`DRAFT -> PUBLISHED -> CLOSED`)**, and batch/individual student assignments.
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

## Architecture Overview & Project Structure

```text
Project/
├── src/main/                # Java 21 Spring Boot backend (config, common, security, auth, user, question, test, attempt, result, Flyway V1–V4)
├── src/test/                # JUnit 5, Mockito & MockMvc integration test suites (45 backend tests)
├── frontend/                # React 18 + Vite 5.4.21 frontend (src/, server.mjs SPA server, railway.toml, tests)
├── samples/                 # Sample 12-column question bulk-import CSV
├── start-local.ps1          # One-command Windows startup script (MySQL2610 + backend + frontend)
├── stop-local.ps1           # Safe shutdown script stopping only processes started by start-local.ps1
├── LOCAL_SETUP_GUIDE.md     # Beginner-friendly Windows local setup & troubleshooting guide
├── RAILWAY_DEPLOYMENT_GUIDE.md  # Production 3-service Railway deployment guide
├── nixpacks.toml            # Railway Java 21 + Maven build toolchain pin
├── railway.toml             # Railway backend build/start/healthcheck config
├── pom.xml                  # Maven configuration (Spring Boot 3.4.2, Java 21)
├── .env.example             # Sample backend environment variables (copy to .env)
└── README.md / API_DOCUMENTATION.md / TESTING_GUIDE.md / PROJECT_DEMONSTRATION_GUIDE.md
```

Module breakdown (`com.janus.exam`):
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
   - `CORS_ALLOWED_ORIGINS` (explicit allowed origins, e.g. `http://localhost:3000,http://localhost:5173,http://127.0.0.1:5173`; wildcard `*` is rejected)
3. Flyway automatically applies `V1`–`V4` migrations on startup (`ddl-auto: validate`).

## RUN PROJECT LOCALLY

> **Important:** The clickable localhost links below work **only while the backend and frontend are running on your own computer**.

- [Open Frontend](http://localhost:5173)
- [Backend](http://localhost:8080)
- [Swagger API Documentation](http://localhost:8080/swagger-ui/index.html)
- [Backend Health](http://localhost:8080/actuator/health)

### Prerequisites
- Java 21 (`JDK 21`), Apache Maven (`mvn`), Node.js LTS (`npm.cmd`), and MySQL (`MySQL2610` on port `3306`).
- Configure private `Project/.env` (from `.env.example`) and `Project/frontend/.env` (`VITE_API_BASE_URL=http://localhost:8080` from `frontend/.env.example`).

### Option 1 — Recommended One-Command PowerShell Start / Stop (Windows)
```powershell
cd "C:\Users\JANUS JENIN A\Documents\HCL\Project"
powershell -ExecutionPolicy Bypass -File .\start-local.ps1
```
To stop only the local backend and frontend processes launched by `start-local.ps1`:
```powershell
powershell -ExecutionPolicy Bypass -File .\stop-local.ps1
```
See [LOCAL_SETUP_GUIDE.md](LOCAL_SETUP_GUIDE.md) for detailed instructions and troubleshooting.

### Option 2 — Manual Two-Terminal Startup & Test Commands (PowerShell)
```powershell
# Terminal 1 — Start backend on port 8080
cd "C:\Users\JANUS JENIN A\Documents\HCL\Project"
mvn spring-boot:run

# Terminal 2 — Start frontend on port 5173
cd "C:\Users\JANUS JENIN A\Documents\HCL\Project\frontend"
npm.cmd run dev

# Verification & Builds
mvn clean test
mvn clean package
cd frontend; npm.cmd test; npm.cmd run build
```

## Production Deployment (Railway — Distinct from Localhost)
Production deployment uses three separate Railway services (**MySQL**, **Backend** from `/Project`, **Frontend** from `/Project/frontend`) configured via [railway.toml](railway.toml), [nixpacks.toml](nixpacks.toml), [frontend/railway.toml](frontend/railway.toml), and [frontend/server.mjs](frontend/server.mjs).

- **Localhost URLs (Development Only):** Frontend `http://localhost:5173`, Backend `http://localhost:8080`.
- **Production URLs (After Deploying on Railway):** *Not yet deployed on Railway from this environment (no Railway CLI/account authorization attached).* Follow [RAILWAY_DEPLOYMENT_GUIDE.md](RAILWAY_DEPLOYMENT_GUIDE.md) to connect GitHub, inject Railway MySQL variables, set `VITE_API_BASE_URL` to your deployed HTTPS backend URL, and verify live public URLs.

### Role Workflows
   - **ADMIN** (`/admin`): Dashboard overview, user provisioning/updates/enabling (`/admin/users`), batch management (`/admin/batches`), plus academic/question/test oversight.
   - **FACULTY** (`/faculty`): Question bank CRUD & CSV bulk import (`/faculty/questions`), test creation/draft editing/sections/publishing/assignments (`/faculty/tests`), evaluation & result publishing (`/faculty/results`), and analytics + CSV report downloads (`/faculty/analytics/:testId`).
   - **STUDENT** (`/student`): Self-registration (`/register`) or admin-created login, active assigned exams, distraction-free timed exam attempt (`/student/exam/:attemptId`) with 30s dirty-only autosave and server-enforced submission, attempt history (`/student/history`), and published result reviews (`/student/results`).

See [frontend/README.md](frontend/README.md), [UI_DESIGN_NOTES.md](UI_DESIGN_NOTES.md), [DEPLOYMENT_REPORT.md](DEPLOYMENT_REPORT.md), [LOCAL_SETUP_GUIDE.md](LOCAL_SETUP_GUIDE.md), [RAILWAY_DEPLOYMENT_GUIDE.md](RAILWAY_DEPLOYMENT_GUIDE.md), [TESTING_GUIDE.md](TESTING_GUIDE.md), [API_DOCUMENTATION.md](API_DOCUMENTATION.md), and [PROJECT_DEMONSTRATION_GUIDE.md](PROJECT_DEMONSTRATION_GUIDE.md).

## Known Limitations
- **Question Types:** Designed for automated objective evaluation (`MCQ`, `MULTI_SELECT`, `TRUE_FALSE`); manual descriptive/essay grading and live camera/tab proctoring are not included.
- **Cloud Hosting:** Production deployment configuration (`railway.toml`, `nixpacks.toml`, `frontend/railway.toml`, `frontend/server.mjs`) is ready, while live Railway provisioning requires your own Railway/GitHub login and billing confirmation.
