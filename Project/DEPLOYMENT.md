# Deployment Guide & Configuration — Online Examination & Assessment Platform

## 1. Railway Project Overview

- **Railway Project Name:** `Online Exam Platform` (`bb389399-1fd0-4c28-b8ff-00cf3e5be03e`)
- **GitHub Repository:** `https://github.com/JanusJenin/HCL` (`main`)

### Live Production URLs
- **Login Portal Selection:** https://frontend-production-b262781e.up.railway.app/login
- **Admin Portal:** https://frontend-production-b262781e.up.railway.app/admin/login
- **Teacher Portal:** https://frontend-production-b262781e.up.railway.app/faculty/login
- **Student Portal:** https://frontend-production-b262781e.up.railway.app/student/login
- **Student Registration:** https://frontend-production-b262781e.up.railway.app/register
- **Backend API Origin:** https://backend-production-6d48ffbc.up.railway.app
- **Swagger / OpenAPI UI:** https://backend-production-6d48ffbc.up.railway.app/swagger-ui/index.html
- **Backend Health Endpoint:** https://backend-production-6d48ffbc.up.railway.app/actuator/health (`{"status":"UP"}`)

---

## 2. Three-Service Production Architecture

### Service 1 — Managed MySQL (`MySQL`)
- **Engine:** MySQL 9 (`mysql:9` / `9.7.4`), persistent volume `/var/lib/mysql`.
- **Network Security:** Private Railway internal networking only (`mysql.railway.internal:3306`, database `railway`); zero public database URL exposed.
- **Schema Management:** Spring Boot backend runs Flyway (`V1__init_schema.sql` through `V5__email_otp_verification.sql`) automatically on boot and validates entities with `spring.jpa.hibernate.ddl-auto=validate`.

### Service 2 — Spring Boot Backend (`/Project/backend`)
- **Service Root Directory:** `/Project/backend`
- **Toolchain (`backend/nixpacks.toml`):** `jdk21`, `maven`
- **Build & Start (`backend/railway.toml`):**
  - Build command: `mvn clean package -DskipTests=false`
  - Start command: `java -jar target/exam-platform-0.0.1-SNAPSHOT.jar`
  - Healthcheck path: `/actuator/health` (`timeout: 180s`)
  - Port binding: `server.port=${PORT:8080}`
- **Configured Production Environment Variables (Names Only):**
  - `DB_URL` (`jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`)
  - `DB_USERNAME` (`${{MySQL.MYSQLUSER}}`)
  - `DB_PASSWORD` (`${{MySQL.MYSQLPASSWORD}}`)
  - `JWT_SECRET` (cryptographically generated Base64 secret stored only in Railway Variables)
  - `CORS_ALLOWED_ORIGINS` (`https://frontend-production-b262781e.up.railway.app`)
  - *Required SMTP Configuration for Email OTP Verification (set via Railway Variables, never commit secrets):*
    - `MAIL_HOST` (e.g., `smtp.gmail.com` or `smtp.resend.com` / `smtp.sendgrid.net`)
    - `MAIL_PORT` (`587`)
    - `MAIL_USERNAME` (SMTP username)
    - `MAIL_PASSWORD` (SMTP app password / API key)
    - `MAIL_FROM` (verified sender address)
    - `MAIL_SMTP_AUTH` (`true`)
    - `MAIL_SMTP_STARTTLS` (`true`)
  - *Temporary Admin Bootstrap / Reset (set only during setup, remove afterward):* `ADMIN_BOOTSTRAP_EMAIL`, `ADMIN_BOOTSTRAP_PASSWORD`, `ADMIN_BOOTSTRAP_NAME`, `ADMIN_BOOTSTRAP_RESET`

### Service 3 — React SPA Frontend (`/Project/frontend`)
- **Service Root Directory:** `/Project/frontend`
- **Build & Start (`frontend/railway.toml`):**
  - Build command: `npm run build`
  - Start command: `npm start` (`node server.mjs`)
  - Healthcheck path: `/`
- **SPA Routing (`frontend/server.mjs`):** Serves compiled static assets from `dist/` and falls back to `dist/index.html` (`HTTP 200`) for all client-side React Router routes so direct refreshes (`/login`, `/admin/login`, `/faculty/login`, `/student/login`, `/register`, `/verify-email`, `/student/results/:id`) never 404.
- **Configured Build Environment Variable:**
  - `VITE_API_BASE_URL` (`https://backend-production-6d48ffbc.up.railway.app`) — injected at Vite build time so zero `localhost` URLs exist in the production bundle.

---

## 3. Production Verification Summary
- `/actuator/health` -> HTTP `200`, `{"status":"UP"}`.
- `/swagger-ui/index.html` -> HTTP `200`.
- `GET /api/v1/auth/batches` with `Origin: https://frontend-production-b262781e.up.railway.app` -> HTTP `200` with matching `Access-Control-Allow-Origin` and active-only cohort filtering (`CSE-2026-PROD`).
- Direct browser refreshes on `/`, `/login`, `/admin/login`, `/faculty/login`, `/student/login`, `/register`, and `/student/results/1` -> HTTP `200`.
- Complete end-to-end public HTTPS Playwright verification across Admin, Faculty, and Student flows (10-question assessment, autosave, refresh resume, bulk evaluation, result publishing, analytics bars, CSV export, mobile `390x844` layout) -> **All Passed with 0 console/CORS/API errors**.
