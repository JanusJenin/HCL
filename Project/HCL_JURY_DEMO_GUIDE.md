# HCL Jury Demonstration Guide — Online Examination & Assessment Platform

## 1. Project Introduction
The **Online Examination & Assessment Platform** is a full-stack academic evaluation suite designed to conduct secure, timed online assessments across **Admin**, **Faculty**, and **Student** roles.

### Public Live Links
- **Frontend Portal:** https://frontend-production-b262781e.up.railway.app
- **Backend REST API:** https://backend-production-6d48ffbc.up.railway.app
- **Swagger OpenAPI Docs:** https://backend-production-6d48ffbc.up.railway.app/swagger-ui/index.html
- **Backend Health Probe:** https://backend-production-6d48ffbc.up.railway.app/actuator/health

---

## 2. Objectives & Technology Stack
- **Role-Separated Governance:** Separate workflows and permissions for Admin, Faculty, and Student accounts.
- **Authoring & Question Diversity:** Support `MCQ`, `MULTI_SELECT`, and `TRUE_FALSE` using Java 21 sealed domain models, Factory creation, and 12-column CSV bulk import (`samples/sample_questions.csv`).
- **Assessment Integrity:** Server-enforced expiry deadlines (`Instant.now()`), dirty-only 30-second autosave, seamless browser-refresh attempt resume, lock-safe submission, and scheduled auto-submission.
- **Accurate Grading & Reporting:** `BigDecimal` precision across `StandardScoringStrategy` and `NegativeMarkingStrategy`, bulk `CompletableFuture` evaluation, transactional publishing, `ResultReport` analytics, and UTF-8 CSV exports.
- **Stack:** Java 21, Spring Boot 3.4.2, Spring Security + JWT, Hibernate/JPA, Flyway (`V1`–`V4`), MySQL 9, React 18, Vite 5, React Router DOM v6, Axios, CSS3.

---

## 3. System Architecture & Folder Structure
- **`Project/backend/`**: Modular monolith (`com.janus.exam`) containing `auth`, `user`, `question`, `test`, `attempt`, `result`, `security`, `config`, and `common` packages, Flyway `V1`–`V4` migrations, and JUnit/MockMvc integration tests (`mvn clean test`, `/Project/backend` Railway root).
- **`Project/frontend/`**: React 18 + Vite SPA with role guards, Axios JWT interceptor, custom CSS design tokens, Vitest tests, and `server.mjs` SPA fallback server (`/Project/frontend` Railway root).
- **`Project/samples/` & Documentation (`Project/`)**: Root documentation, local PowerShell helpers (`start-local.ps1`, `stop-local.ps1`), and sample CSV import fixtures.

---

## 4. Database Design Summary (16 Relational Tables)
Managed via Flyway migrations (`V1`–`V4`) and validated by Hibernate (`ddl-auto: validate`):
- **Identity & Cohorts:** `role`, `app_user` (with `token_version`), `batch`, `student`, `faculty`
- **Question Bank:** `question`, `option`, `tag`, `question_tag`
- **Examinations:** `test`, `test_section`, `test_question`, `test_assignment`
- **Execution & Analytics:** `attempt` (unique active/attempt constraint, `question_order`, `expires_at`), `attempt_answer`, `result` (evaluation + `published_at`)

---

## 5. Role Workflows & Complete Examination Lifecycle
1. **Admin Workflow (`/admin`):** Manage platform users (`/admin/users`), create/activate/deactivate Academic Batches (`/admin/batches`), and monitor platform summary metrics.
2. **Public Student Registration (`/register`):** Loads only **active** batches dynamically via `GET /api/v1/auth/batches` (`CSE Production Cohort (CSE-2026-PROD)`), auto-populates Department & Academic Year read-only, validates duplicate email/roll number, and assigns `STUDENT` role server-side.
3. **Faculty Question Bank & Test Publishing (`/faculty`):**
   - Create `MCQ`, `MULTI_SELECT`, and `TRUE_FALSE` questions (or import via CSV).
   - Build sectioned drafts and add questions — **publishing is blocked in both UI and backend (`400 Bad Request`) when fewer than 10 questions are mapped** (`10` or more required).
   - Assign published exams to active cohorts or selected students (`Enterprise Full-Stack Assessment`, 10 questions across 2 sections).
4. **Student Examination & Autosave (`/student/exam/:attemptId`):**
   - Start assigned active-window test -> server locks deadline and loads sectioned questions + live palette completion progress bar.
   - Select answers, toggle **Mark for Review**, observe 30s dirty-only / manual save, refresh browser (`F5`) to prove attempt resume restores saved state, and submit cleanly.
5. **Evaluation, Publishing & Analytics (`/faculty/results`, `/faculty/analytics/:testId`):**
   - Bulk evaluate submitted/auto-submitted attempts -> publish results transactionally -> inspect Topper Rankings, Section-Wise Performance bars, Question Difficulty Index bars, and download RFC 4180 UTF-8 CSV exports.
   - Students then view published score breakdowns, `(Your Choice)` vs `✓ Correct Answer` tags, and explanations under `/student/results`.

---

## 6. Security Highlights
- Stateless Bearer JWT validation with signature verification and `tokenVersion` invalidation on logout or password change.
- BCrypt password hashing; zero secrets committed to Git or returned in JSON payloads.
- Explicit CORS origin restriction, per-IP auth rate limiting, strict role guards (`401`/`403`), pre-evaluation answer-key hiding, and service-level IDOR ownership checks.

---

## 7. Verified Test & Public Live Results
- **Backend (`Project/backend/`):** `45/45` JUnit/MockMvc tests passing (`mvn clean test` & `mvn clean package`).
- **Frontend (`Project/frontend/`):** `13/13` Vitest tests passing (`npm.cmd test`) & Vite production build clean (`npm.cmd run build`).
- **Public Production URLs (`Online Exam Platform` on Railway):** Verified live student registration (`CSE-2026-PROD`), 10-question exam lifecycle (save, refresh resume, submit), Faculty bulk evaluation/publishing/analytics/CSV export, Student result review, Admin dashboard/batch management, SPA route refresh (`HTTP 200`), and responsive `390x844` mobile layout with zero console or CORS errors.

---

## 8. Recommended Live Demonstration Sequence (5–7 Minutes)
1. **Show Public Health & Swagger:** Open `https://backend-production-6d48ffbc.up.railway.app/actuator/health` (`{"status":"UP"}`) and Swagger UI.
2. **Public Student Registration:** Open `https://frontend-production-b262781e.up.railway.app/register`, pick `CSE Production Cohort (CSE-2026-PROD)` from the dynamic dropdown (note auto-filled Department and absence of inactive batches), and register a brand-new demonstration student.
3. **Student 10-Question Exam & Resume:** Launch **Enterprise Full-Stack Assessment**, answer `MCQ`, `MULTI_SELECT`, and `TRUE_FALSE` items, mark one for review, hit browser **Refresh (`F5`)** to prove live autosave & resume, and submit.
4. **Faculty Evaluation, Analytics & CSV:** Log in with your prepared faculty demonstration credentials *(kept private, never hardcoded in docs)* -> show `10 / 10 min` enforcement, run **Bulk Evaluate** + **Publish Results**, display **Analytics** progress bars, and download the CSV report.
5. **Student Result Review & Admin Controls:** Switch back to the registered student -> show **Published Results** review + explanations; optionally demonstrate Admin **Batch Management** and responsive mobile drawer layout (`390x844`).

---

## 9. Known Limitations
- Automated scoring covers objective types (`MCQ`, `MULTI_SELECT`, `TRUE_FALSE`); manual essay grading and webcam/tab proctoring are not included in this release.
- Cloud uptime depends on your Railway workspace plan limits.
