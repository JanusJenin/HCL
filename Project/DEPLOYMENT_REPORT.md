# Deployment Readiness & Verification Report — Online Examination & Assessment Platform

**Report Date:** December 17, 2026  
**Project Root:** `C:\Users\JANUS JENIN A\Documents\HCL\Project`  
**GitHub Repository:** `https://github.com/JanusJenin/HCL` (`main`)

---

## 1. Live Production Deployment (Railway)

- **Railway Project Name:** `Online Exam Platform` (`bb389399-1fd0-4c28-b8ff-00cf3e5be03e`)
- **Service A — MySQL (`MySQL`):** Provisioned privately on Railway (`SUCCESS`, MySQL 9.7.4, internal network `mysql.railway.internal:3306`, persistent volume `/var/lib/mysql`). Flyway `V1`–`V4` applied live; `V5__email_otp_verification.sql` is ready in repository and awaits SMTP configuration before deploying backend. Hibernate `ddl-auto: validate` enforced.
- **Service B — Spring Boot Backend (`/Project/backend`):**
  - **Public HTTPS URL:** `https://backend-production-6d48ffbc.up.railway.app`
  - **Health Check:** `https://backend-production-6d48ffbc.up.railway.app/actuator/health` -> **HTTP 200 `{"status":"UP"}`**
  - **Swagger / OpenAPI UI:** `https://backend-production-6d48ffbc.up.railway.app/swagger-ui/index.html` -> **HTTP 200**
  - **CORS Origin:** Configured explicitly to `https://frontend-production-b262781e.up.railway.app` (verified `Access-Control-Allow-Origin` header matches cleanly).
- **Service C — React Frontend (`/Project/frontend`):**
  - **Public HTTPS URL:** `https://frontend-production-b262781e.up.railway.app`
  - **API Build Integration:** Built on Railway with `VITE_API_BASE_URL=https://backend-production-6d48ffbc.up.railway.app` (confirmed no `localhost:8080` references in compiled bundle).
  - **SPA Fallback (`server.mjs`):** Confirmed **HTTP 200** on direct load and browser refresh across `/`, `/login`, `/register`, and `/student/results/1`.

---

## 2. Production Database & Demo Preparation

- **Active Production Cohort:** `CSE-2026-PROD` (`CSE Production Cohort`, Department: `Computer Science & Engineering`, Academic Year: `2026-2027`). Inactive batch `ECE-INACTIVE-PROD` is excluded from `/api/v1/auth/batches`.
- **10-Question Validation & Sample Examination:**
  - Verified live production backend rejects `< 10` question publishing with **HTTP 400** (`Examination must contain at least 10 questions before publishing (currently 1)`).
  - Verified live publishing succeeds with **10** questions (`HTTP 200`) and **11** questions (`HTTP 200`).
  - Published **`Enterprise Full-Stack Assessment`** (10 distinct questions across 2 sections covering `MCQ`, `MULTI_SELECT`, and `TRUE_FALSE`, `20.00` total marks, negative marking enabled) assigned to `CSE-2026-PROD`.

---

## 3. Automated & Live Public End-to-End Verification Results

| Verification | Scope | Observed Result |
| :--- | :--- | :--- |
| **Backend Automated Suite** | `mvn clean test` & `mvn clean package` | **51/51 tests passed**, 0 failures/errors; built executable JAR cleanly |
| **Frontend Automated Suite** | `npm.cmd test` & `npm.cmd run build` | **16/16 tests passed** across 5 test files; Vite production build succeeded |
| **Public Registration (`/register`)** | Railway HTTPS frontend + Railway MySQL backend | Active batch dropdown dynamically populated `CSE-2026-PROD` (omitting inactive cohort), auto-populated Department, registered new student, redirected to `/student` |
| **Public Student Exam Workflow** | `Enterprise Full-Stack Assessment` (10 questions) | Loaded 2 sections & 10 questions, server countdown timer, palette progress bar, MCQ / MULTI_SELECT / TRUE_FALSE answers, Mark for Review, **page refresh & resume**, submission, and RBAC `403` guard on `/admin/users` |
| **Public Faculty Workflow** | Evaluation, Publishing, Analytics & CSV | Evaluated attempt (`1/1`), published results, verified Section-Wise & Difficulty Index progress bars, downloaded UTF-8 CSV report cleanly |
| **Public Student Result Review** | `/student/results` & `/student/results/1` | Verified score breakdown bar, `6.00 / 20.00` (`30.00%`), `(Your Choice)` & `✓ Correct Answer` tags, and explanations |
| **Public Admin & Mobile (`390x844`)** | `/admin`, `/admin/users`, `/admin/batches` | Verified Admin overview, account search, batch list, mobile drawer navigation, and zero console/CORS/API errors |

---

## 4. Known Limitations
- **Pending Live SMTP Configuration:** Email OTP delivery (`MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM`, `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS`) is implemented and unit/integration tested with `TestMailCapture` / `JavaMailSender`; live Railway email delivery awaits configuring those `MAIL_*` environment variables on Railway `backend` before redeploying `V5` + OTP changes.
- **Question Types:** Designed for automated objective evaluation (`MCQ`, `MULTI_SELECT`, `TRUE_FALSE`); subjective free-text grading and webcam/tab proctoring are not included in this release.
- **Railway Trial Plan Limits:** Deployed under the Railway Trial environment; trial usage credits/quotas are governed by your Railway workspace plan.
