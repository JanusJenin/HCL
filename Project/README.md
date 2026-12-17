# Online Examination & Assessment Platform

A production-deployed **Java 21 + Spring Boot 3.4.2 + MySQL + React 18 + Vite** platform for managing users, academic cohorts, multi-type question banks, scheduled examinations, batch/student assignments, server-timed student attempts with dirty-only autosave and refresh resume, automated evaluation (with negative marking), transactional result publishing, analytical dashboards, and RFC 4180 UTF-8 CSV exports.

### Live Application

- **Portal Selection:** https://frontend-production-b262781e.up.railway.app/login
- **Admin Login Portal:** https://frontend-production-b262781e.up.railway.app/admin/login
- **Teacher (Faculty) Login Portal:** https://frontend-production-b262781e.up.railway.app/faculty/login
- **Student Login Portal:** https://frontend-production-b262781e.up.railway.app/student/login
- **Student Registration:** https://frontend-production-b262781e.up.railway.app/register
- **Email OTP Verification:** https://frontend-production-b262781e.up.railway.app/verify-email
- **Backend:** https://backend-production-6d48ffbc.up.railway.app
- **Swagger API:** https://backend-production-6d48ffbc.up.railway.app/swagger-ui/index.html
- **Health:** https://backend-production-6d48ffbc.up.railway.app/actuator/health

---

## Project Overview

Academic institutions and training programs need a dependable, tamper-resistant platform for conducting online assessments from authoring through analytics. **Online Examination & Assessment Platform** separates concerns across a stateless Spring Boot REST API backend, a Flyway-governed MySQL database, and a responsive React SPA frontend.

### Problem Statement & Objectives
Traditional paper workflows and loosely secured assessment scripts suffer from client-side timer manipulation, lost responses during brief network drops, slow manual grading, and answer-key leakage before submission.

**Core Objectives:**
- Enforce strict role-based workflows for **Admin**, **Faculty**, and **Student** accounts using stateless JWT authentication and BCrypt hashing.
- Support structured Question Bank authoring (`MCQ`, `MULTI_SELECT`, `TRUE_FALSE`) with 12-column CSV bulk import and minimum 10-question publishing readiness checks.
- Guarantee exam integrity through server-authoritative expiry timestamps, dirty-only 30-second & immediate autosave, seamless attempt resume on page reload, lock-protected submission, and scheduled auto-submission.
- Automate objective grading (`StandardScoringStrategy`, `NegativeMarkingStrategy`), bulk evaluation, transactional result publishing, visual analytics, and CSV reporting.

---

## Repository & Folder Organization

```text
Project/
├── frontend/                   # React 18 + Vite 5 SPA & Railway Node production server
│   ├── src/                    # Components, contexts, Axios services, role pages, Vitest suite
│   ├── index.html
│   ├── package.json
│   ├── package-lock.json
│   ├── vite.config.js
│   ├── server.mjs              # Static SPA host with React Router fallback
│   ├── railway.toml
│   ├── .env.example
│   ├── .gitignore
│   └── README.md
│
├── backend/                    # Java 21 + Spring Boot 3.4.2 REST API & Flyway migrations
│   ├── src/
│   │   ├── main/               # Entities, repositories, services, controllers, V1–V5 SQL migrations
│   │   └── test/               # JUnit 5, Mockito & MockMvc integration tests (51 tests)
│   ├── pom.xml
│   ├── nixpacks.toml
│   ├── railway.toml
│   ├── .env.example
│   └── .gitignore
│
├── samples/                    # Sample 12-column CSV file (sample_questions.csv)
├── start-local.ps1             # Windows local runner (MySQL2610 + backend + frontend)
├── stop-local.ps1              # Stops only processes started by start-local.ps1
├── README.md
├── DEPLOYMENT.md
├── DEPLOYMENT_REPORT.md
├── RAILWAY_DEPLOYMENT_GUIDE.md
├── HCL_JURY_DEMO_GUIDE.md
├── DEMO_GUIDE.md
├── LOCAL_SETUP_GUIDE.md
├── PROJECT_OVERVIEW.md
├── ARCHITECTURE.md
├── DATABASE_DESIGN.md
├── API_DOCUMENTATION.md
├── TESTING_GUIDE.md
├── UI_DESIGN_NOTES.md
├── DEVELOPMENT_PROGRESS.md
└── .gitignore
```

- **`Project/frontend/`**: Contains all React user interface modules, role-based routes, Axios client configuration, CSS design tokens, Vitest tests, and `server.mjs` SPA fallback server (`Root Directory = /Project/frontend` on Railway).
- **`Project/backend/`**: Contains all Java 21 source code, Spring Security & JWT configuration, JPA entities/repositories, Flyway SQL migrations (`V1`–`V5`), Maven `pom.xml`, and automated tests (`Root Directory = /Project/backend` on Railway).

---

## Technology Stack

- **Backend:** Java 21, Spring Boot 3.4.2 (`Web`, `Data JPA`, `Validation`, `Security`, `Actuator`, `Mail`), Hibernate 6, Flyway, Springdoc OpenAPI (`2.8.6`)
- **Frontend:** React 18.3.1, Vite 5.4.21, React Router DOM v6, Axios, Lucide React, CSS3
- **Database:** MySQL 8+ / 9+ (Flyway migrations `V1`–`V5`, `ddl-auto: validate`)
- **Testing:** JUnit 5, Mockito, Spring MockMvc, H2 MySQL-compatibility profile; Vitest, React Testing Library, `jsdom`
- **Cloud Hosting:** Railway (`MySQL`, `backend`, `frontend`)

---

## Platform Features & Modules

### Admin Module (`/admin`, `/admin/login`)
- Role-restricted Administrator login portal (`/admin/login`) with server-side `expectedRole` validation
- Platform metrics dashboard (`Total Users`, `Faculty`, `Students`, `Batches`, `Examinations`) and **Create Teacher** shortcut
- User directory, role filtering, **Create Teacher** & **Create User** provisioning (`ADMIN`, `FACULTY`, `STUDENT`), email verification status badges (`VERIFIED` / `PENDING`), **Resend OTP** / Admin-controlled verification, password reset (`Reset Password`), updates, and enable/disable controls (`/admin/users`)
- Academic cohort CRUD & active/inactive status toggling (`/admin/batches`)

### Faculty Module (`/faculty`, `/faculty/login`)
- Question Bank authoring (`MCQ`, `MULTI_SELECT`, `TRUE_FALSE`), tags/difficulty filters, and 12-column CSV bulk import (`/faculty/questions`)
- Multi-section test creation, draft updates, filter-based question selection, **enforced 10-question minimum before publishing**, and schedule/marks validation (`/faculty/tests`)
- Cohort and individual student assignment (`/faculty/tests/:testId`)
- Single & bulk `CompletableFuture` evaluation, transactional result publishing, topper rankings, section/difficulty analytics bars, and UTF-8 CSV downloads (`/faculty/results`, `/faculty/analytics/:testId`)

### Student Module (`/student`, `/student/login`)
- Public self-registration (`/register`) featuring a live active-batch dropdown (`GET /api/v1/auth/batches`), password confirmation, and 6-digit **Email OTP Verification** (`/verify-email`) before activating account login access
- Assigned active-window examination dashboard, pre-exam instructions modal, server-authoritative countdown timer, question palette progress bar, Mark for Review, 30s dirty-only & immediate autosave, browser-refresh attempt resume, and lock-safe submission (`/student/exam/:attemptId`)
- Attempt history (`/student/history`) and post-publication score breakdown, answer highlights, and explanations (`/student/results`, `/student/results/:resultId`)

---

## Architecture, Database & Security

- **Modular Monolith (`com.janus.exam`):** Organized across `auth`, `user`, `question`, `test`, `attempt`, `result`, `security`, `config`, and `common` with standard `ApiResponse<T>` envelopes and centralized `GlobalExceptionHandler`. See [ARCHITECTURE.md](ARCHITECTURE.md).
- **Relational Schema (17 Tables):** Governed by immutable Flyway migrations `V1`–`V5` (`role`, `app_user`, `email_verification_otp`, `batch`, `student`, `faculty`, `question`, `option`, `tag`, `question_tag`, `test`, `test_section`, `test_question`, `test_assignment`, `attempt`, `attempt_answer`, `result`). See [DATABASE_DESIGN.md](DATABASE_DESIGN.md).
- **Security Controls:**
  - Stateless HMAC-SHA256 JWT (`uid`, `role`, token-version `tv` revocation on logout/password change)
  - BCrypt password hashing
  - Explicit origin CORS allowlist (`CORS_ALLOWED_ORIGINS`), security response headers, and per-IP auth rate limiting
  - Pre-submission/pre-publication answer-key hiding and strict IDOR ownership validation

---

## Testing Verification

- **Backend (`Project/backend/`):** `mvn clean test` & `mvn package -DskipTests` -> **51/51 tests passed**, `0` failures, `0` errors (`BUILD SUCCESS`).
- **Frontend (`Project/frontend/`):** `npm.cmd test` & `npm.cmd run build` -> **16/16 tests passed** across 5 Vitest suites; optimized production bundle built in `dist/`.
- **Live Public End-to-End (Railway HTTPS):** Verified public registration, active batch filtering, 10-question exam workflow (start, autosave, refresh resume, submit), Faculty evaluation/publishing/analytics/CSV export, Student result review, Admin cohort management, RBAC `403`, direct SPA route refresh (`HTTP 200`), and responsive `390x844` mobile layout with zero console or network errors. See [TESTING_GUIDE.md](TESTING_GUIDE.md).

---

## Local Setup Instructions

1. Ensure MySQL (`MySQL2610` on port `3306`) is running locally.
2. Copy [`backend/.env.example`](backend/.env.example) to `backend/.env` and set your local `DB_PASSWORD` and random `JWT_SECRET`.
3. Copy [`frontend/.env.example`](frontend/.env.example) to `frontend/.env` (`VITE_API_BASE_URL=http://localhost:8080`).
4. Run one-command startup from `Project/`:
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\start-local.ps1
   ```
   Or manually run `mvn spring-boot:run` in `Project/backend/` and `npm.cmd run dev` in `Project/frontend/`.
5. Stop local app servers cleanly with:
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\stop-local.ps1
   ```
See [LOCAL_SETUP_GUIDE.md](LOCAL_SETUP_GUIDE.md) for troubleshooting.

---

## Deployment Information

Hosted on Railway project **`Online Exam Platform`** across three services (`MySQL`, `backend` rooted at `/Project/backend`, and `frontend` rooted at `/Project/frontend`). Full architecture, environment variable names, and verification records are in [DEPLOYMENT.md](DEPLOYMENT.md), [DEPLOYMENT_REPORT.md](DEPLOYMENT_REPORT.md), and [RAILWAY_DEPLOYMENT_GUIDE.md](RAILWAY_DEPLOYMENT_GUIDE.md).

---

## Known Limitations
- **Question Types:** Automated evaluation supports objective types (`MCQ`, `MULTI_SELECT`, `TRUE_FALSE`); free-text essay grading and webcam/browser-tab proctoring are outside this release's scope.
- **Railway Trial Quotas:** Live cloud availability and compute runtime depend on your Railway workspace Trial/Hobby plan limits.

For step-by-step live jury walkthrough instructions, see [HCL_JURY_DEMO_GUIDE.md](HCL_JURY_DEMO_GUIDE.md).
