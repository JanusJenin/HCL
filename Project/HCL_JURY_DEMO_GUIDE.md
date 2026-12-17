# HCL Jury Demonstration Guide — Online Examination & Assessment Platform

## 1. Project Introduction
The **Online Examination & Assessment Platform** is a full-stack web application designed for academic institutions to conduct secure, timed online assessments across **Admin**, **Faculty**, and **Student** roles.

---

## 2. Problem Statement
Traditional paper exams and basic online quiz forms suffer from critical operational and security gaps:
- **Client Timer Manipulation:** Relying on browser JavaScript clocks allows users to pause or extend examination deadlines.
- **Lost Progress on Network Drops:** Without periodic autosave and persisted randomization, refreshing a browser wipes student answers or reorders questions unpredictably.
- **Delayed Grading & Missing Analytics:** Manual grading slows result publication and offers little insight into section-wise scores or question difficulty.
- **Weak Access Controls (IDOR & Key Leakage):** Poorly secured endpoints can expose answer keys during an exam or leak unpublished scores across student accounts.

---

## 3. Project Objectives
1. Enforce strict role separation (**Admin**, **Faculty**, **Student**) with stateless JWT authentication and BCrypt password hashing.
2. Support diverse objective questions (`MCQ`, `MULTI_SELECT`, `TRUE_FALSE`), CSV bulk import, and a strict **10-question minimum before publishing any examination**.
3. Guarantee exam integrity with server-authoritative timers, 30-second dirty-only autosave, seamless browser-refresh resume, and automatic expiry submission.
4. Automate objective scoring (including optional negative marking via `BigDecimal`), transactional result publishing, analytical dashboards, and CSV report downloads.

---

## 4. Technology Stack
- **Backend:** Java 21, Spring Boot 3.4.2 (`Web`, `Data JPA`, `Security`, `Validation`, `Actuator`, `Mail`), Hibernate 6, Flyway (`V1`–`V4`), Springdoc OpenAPI (`2.8.6`)
- **Frontend:** React 18.3.1, Vite 5.4.21, React Router DOM v6, Axios, Lucide React, CSS3
- **Database:** MySQL 9 (production on Railway private network) / MySQL (`exam_platform` locally)
- **Testing:** JUnit 5, Mockito, Spring MockMvc, H2 MySQL-compatibility profile; Vitest, React Testing Library, `jsdom`
- **Cloud Hosting:** Railway (`Online Exam Platform` — `MySQL`, `backend`, `frontend`)

---

## 5. Architecture Explanation
The backend (`Project/backend/`, package `com.janus.exam`) follows a clean **Modular Monolith** layered architecture:
- **Controllers (`@RestController`):** Validate incoming payloads (`@Valid`), extract verified JWT principals (`UserPrincipal`), and wrap responses in a standard `ApiResponse<T>` envelope.
- **Services (`@Service`, `@Transactional`):** Enforce ownership, test scheduling, 10-question publish rules, locking (`PESSIMISTIC_WRITE`), scoring strategies, and analytics computation.
- **Repositories (`JpaRepository`):** Execute parameterized Hibernate/JPA queries and targeted `JOIN FETCH` queries to prevent N+1 database overhead.
- **Frontend (`Project/frontend/`):** React SPA communicating via Axios with Bearer JWT headers, role-protected route guards (`ProtectedRoute`), and a Node HTTP static server (`server.mjs`) that falls back to `index.html` on direct route refreshes.

---

## 6. Frontend and Backend Folder Explanation
```text
Project/
├── backend/     # Spring Boot Java 21 API, Flyway migrations, pom.xml, nixpacks.toml, railway.toml, 51 JUnit/MockMvc tests
├── frontend/    # React 18 + Vite 5 UI, Axios services, CSS3 design system, server.mjs, railway.toml, 16 Vitest tests
├── samples/     # Sample 12-column CSV import file (sample_questions.csv)
├── start-local.ps1 / stop-local.ps1   # Beginner-friendly Windows PowerShell startup/shutdown scripts
└── README.md / DEPLOYMENT.md / HCL_JURY_DEMO_GUIDE.md / ...
```

---

## 7. Database Design
The relational schema contains **17 tables** managed cleanly by immutable Flyway migrations (`V1`–`V5`) and validated by Hibernate (`ddl-auto: validate`):
- **Users, Verification & Cohorts:** `role`, `app_user` (`email_verified`, `email_verified_at`, `token_version`), `email_verification_otp`, `batch`, `student`, `faculty`
- **Question Bank:** `question`, `option`, `tag`, `question_tag`
- **Tests & Assignments:** `test`, `test_section`, `test_question`, `test_assignment`
- **Attempts & Results:** `attempt` (`expires_at`, `question_order`, `status`), `attempt_answer`, `result` (`obtained_marks`, `percentage`, `passed`, `published`, `published_at`)

---

## 8. Admin Workflow (`/admin`, `/admin/login`)
- Sign in through `/admin/login` (strictly restricted to `ADMIN` accounts) and view platform KPIs (Total Users, Faculty, Students, Batches, Examinations).
- Search, provision (**Create Teacher** / **Create User** for `ADMIN`, `FACULTY`, `STUDENT`), edit, reset passwords (`Reset Password` revoking old JWT sessions), or enable/disable accounts (`/admin/users`).
- Create and toggle Academic Batches active/inactive (`/admin/batches`). Only active batches appear in public student registration.
- *Controlled Admin Bootstrap / Recovery:* First-time Admin provisioning or emergency Admin password recovery runs strictly via server environment variables (`ADMIN_BOOTSTRAP_EMAIL`, `ADMIN_BOOTSTRAP_PASSWORD`, `ADMIN_BOOTSTRAP_RESET=true`), never via public registration.

---

## 9. Faculty Workflow (`/faculty`, `/faculty/login`)
- Sign in through `/faculty/login` (strictly restricted to `FACULTY` accounts).
- Author `MCQ`, `MULTI_SELECT`, and `TRUE_FALSE` questions with marks, negative marks, tags, and explanations, or bulk-import via CSV (`/faculty/questions`).
- Build multi-section drafts, configure exam schedule/duration/passing marks, and monitor the **Publish Readiness (`current / 10 min`)** bar — publishing is blocked below `10` questions (`/faculty/tests`).
- Assign published exams to active cohorts or specific students.
- Run **Bulk Evaluate**, click **Publish Results**, inspect Topper Rankings & Section/Difficulty progress bars, and download RFC 4180 UTF-8 CSV exports (`/faculty/analytics/:testId`).

---

## 10. Student Workflow (`/student`, `/student/login`, `/register`, `/verify-email`)
- Sign in through `/student/login` or self-register publicly on `/register` using the dynamic **Academic Batch** dropdown (`GET /api/v1/auth/batches`), which hides inactive cohorts and auto-populates **Department**, then verify your 6-digit OTP on `/verify-email` before logging in.
- View active assigned examinations on `/student`, review instructions, attend timed exams, mark questions for review, rely on automatic 30s dirty-only autosave, resume cleanly after browser reload, submit, and inspect published scores + explanations (`/student/results`).

---

## 11. Complete Examination Lifecycle
1. **Create Draft Test** (`DRAFT`) -> Add sections & `>= 10` questions.
2. **Publish Test** (`PUBLISHED`) -> Assign to active batch.
3. **Start Attempt** (`IN_PROGRESS`) -> Server locks `expires_at = min(now + duration, test.endTime)`.
4. **Autosave & Resume** -> Dirty answers save via idempotent `PUT /api/v1/attempts/{id}/answers`; `/resume` restores saved state without reshuffling options.
5. **Submit or Auto-Submit** (`SUBMITTED` / `AUTO_SUBMITTED`) -> Manual submit uses pessimistic lock; background `@Scheduled` job closes expired attempts.
6. **Evaluate & Publish** (`EVALUATED`) -> Scoring strategy computes `BigDecimal` marks & percentages; faculty publishes results so students can review answer keys and explanations.

---

## 12. Authentication and Security
- **JWT & Token Revocation:** HMAC-SHA256 tokens embed `uid`, `role`, and `tv` (`tokenVersion`); logout and password changes increment `token_version` so old tokens immediately become `401 Unauthorized`.
- **BCrypt Hashing:** Passwords are salted and hashed with BCrypt; plain-text secrets are never stored or returned.
- **RBAC & IDOR Protection:** Endpoint filters + service ownership checks block students from faculty/admin APIs (`403`), block cross-faculty edits (`403`), hide unpublished scores, and strip answer keys during active attempts.
- **Hardening:** Strict `CORS_ALLOWED_ORIGINS` allowlist, `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, `Cache-Control: no-store`, and per-IP auth rate limiting (`429`).

---

## 13. Testing Results
- **Backend (`Project/backend/`):** `mvn clean test` & `mvn clean package` -> **51/51 tests passed**, `0` failures, `0` errors (`BUILD SUCCESS`).
- **Frontend (`Project/frontend/`):** `npm.cmd test` & `npm.cmd run build` -> **16/16 tests passed** across 5 Vitest files (`vitest run`); Vite build clean.
- **Live Public Production Verification:** End-to-end desktop (`1280x800`), mobile (`390x844`), and CORS checks passed against the deployed Railway HTTPS domains with zero console or failed API errors.

---

## 14. Railway Deployment & Local Startup
- **Cloud Architecture (`Online Exam Platform` on Railway):**
  - `MySQL`: Private managed MySQL 9 (`mysql.railway.internal:3306`)
  - `backend` (`/Project/backend`): Java 21 + Maven build + `/actuator/health` check
  - `frontend` (`/Project/frontend`): Vite build (`VITE_API_BASE_URL` baked at build time) + `server.mjs` SPA server
- **Running Locally on Windows (Optional Offline Backup):**
  1. Configure `Project/backend/.env` (from `backend/.env.example`) and `Project/frontend/.env` (from `frontend/.env.example`).
  2. From `Project/`, run:
     ```powershell
     powershell -ExecutionPolicy Bypass -File .\start-local.ps1
     ```
  3. Stop local servers cleanly afterward with `.\stop-local.ps1`. See [LOCAL_SETUP_GUIDE.md](LOCAL_SETUP_GUIDE.md).

---

## 15. Public URLs
- **Login Portal Selection:** https://frontend-production-b262781e.up.railway.app/login
- **Admin Portal:** https://frontend-production-b262781e.up.railway.app/admin/login
- **Teacher Portal:** https://frontend-production-b262781e.up.railway.app/faculty/login
- **Student Portal:** https://frontend-production-b262781e.up.railway.app/student/login
- **Student Registration:** https://frontend-production-b262781e.up.railway.app/register
- **Backend API:** https://backend-production-6d48ffbc.up.railway.app
- **Swagger OpenAPI UI:** https://backend-production-6d48ffbc.up.railway.app/swagger-ui/index.html
- **Backend Health Endpoint:** https://backend-production-6d48ffbc.up.railway.app/actuator/health (`{"status":"UP"}`)

---

## 16. Known Limitations
- Supports automated objective grading (`MCQ`, `MULTI_SELECT`, `TRUE_FALSE`); essay/subjective grading and webcam/tab proctoring are not included in this version.
- Live cloud availability runs under your Railway workspace Trial plan limits.

---

## 17. Suggested Live Demonstration Sequence (5–7 Minutes)
1. **Verify Health & Portal Selection (`/login`):** Show `/actuator/health` returning `{"status":"UP"}`, open `/login` to present the **Admin Portal**, **Teacher Portal**, and **Student Portal** cards, and optionally demonstrate cross-role rejection on `/admin/login`.
2. **Admin User & Teacher Management (`/admin/login` -> `/admin/users`):** Log in as Admin, show **Create Teacher** / **Create User** (`FACULTY` / `ADMIN` provisioning) and **Reset Password** on faculty accounts, and review Batch Management.
3. **Public Student Registration (`/register`):** Pick `CSE Production Cohort (CSE-2026-PROD)` from the dynamic dropdown (point out auto-filled Department and absence of inactive batches) and register a new student account.
4. **10-Question Exam, Autosave & Refresh Resume (`/student/login`):** Start **Enterprise Full-Stack Assessment**, answer `MCQ`, `MULTI_SELECT`, and `TRUE_FALSE` items, mark one for review, refresh the browser (`F5`) to prove live resume restores answers + timer, and submit.
5. **Faculty Publishing & Analytics (`/faculty/login`):** Log in through the Teacher Portal using your faculty account -> show the `10 / 10 min` readiness validation -> run **Bulk Evaluate** -> **Publish Results** -> inspect **Analytics & CSV** and download the CSV report.
6. **Student Result Review:** Switch back to the student account to view published marks, `(Your Choice)` vs `✓ Correct Answer` tags, and explanations.

*(Keep production demonstration passwords private — never hardcode or commit production passwords into documentation.)*

---

## 18. Possible Technical Questions and Simple Answers

1. **Why can a student not spoof their countdown timer by changing their laptop clock or modifying frontend JavaScript?**  
   Because the browser timer is display-only. The Spring Boot backend stores `expires_at` in UTC on the server (`Instant.now()`) and rejects any `/answers` or `/submit` call once `Instant.now()` passes `expires_at` — automatically transitioning expired attempts to `AUTO_SUBMITTED`.
2. **What happens if a student refreshes the page or loses Wi-Fi mid-exam?**  
   Dirty answers sync immediately on Save Answer and every 30 seconds via an idempotent `PUT` endpoint (updating existing `attempt_answer` rows instead of duplicating them). Refreshing calls `/resume`, which reloads the exact persisted question/option order (`question_order`) and remaining server time.
3. **How do you prevent race conditions if a student clicks Submit twice or clicks Submit right when the background scheduler runs?**  
   Submission uses database pessimistic locking (`PESSIMISTIC_WRITE` on the `Attempt` row) inside a transaction, plus `@Transactional(propagation = REQUIRES_NEW)` in the expiry scheduler so concurrent manual and scheduled submissions cannot double-submit or corrupt state.
4. **Why is `BigDecimal` used instead of `double` for scoring and percentages?**  
   Binary floating-point (`double`) introduces rounding drift on fractional negative marks like `0.25` or `0.75`. `BigDecimal` guarantees exact decimal arithmetic across question marks, negative deductions, and percentage rounding.
5. **How did you ensure inactive or fake batch codes cannot be used during student registration?**  
   The public `/api/v1/auth/batches` endpoint queries only `active = true` cohorts to populate the registration dropdown, and the registration service validates the submitted `batchCode` against active database records before assigning the `STUDENT` role server-side.
6. **How do you prevent students from seeing answer keys or other students' results (IDOR)?**  
   During `IN_PROGRESS` attempts, DTOs strip `correct` and `explanation` fields completely. Result queries verify that the requesting user ID from the JWT matches `attempt.student.user.id`, and students can only open a result after `published = true`.
7. **Why separate `Project/frontend/` and `Project/backend/` instead of keeping one root folder?**  
   Clear separation allows independent builds (`mvn clean package` vs `npm run build`), isolated dependency/environment management, and dedicated Railway services (`/Project/backend` and `/Project/frontend`) scaling independently.
