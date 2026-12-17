# Deployment Readiness & Verification Report — Online Examination & Assessment Platform

**Report Date:** December 17, 2026  
**Project Root:** `C:\Users\JANUS JENIN A\Documents\HCL\Project`  
**GitHub Repository:** `https://github.com/JanusJenin/HCL`

---

## 1. Local & Full-Stack Build / Test Verification

| Check | Scope | Command | Observed Outcome |
| :--- | :--- | :--- | :--- |
| **Backend Integration & Unit Suite** | Phases 2–15 + public batch dropdown + 10-question publish minimum | `mvn clean test` | **45/45 tests passed**, 0 failures, 0 errors, `BUILD SUCCESS` |
| **Backend Production JAR** | Spring Boot 3.4.2 executable artifact | `mvn package -DskipTests` | Built `target/exam-platform-0.0.1-SNAPSHOT.jar` cleanly |
| **Frontend Component & Unit Suite** | API client, auth/routes, exam attempt, registration dropdown, 10-question publish UI | `npm.cmd test` | **13/13 tests passed** across 4 test files (`vitest run`) |
| **Frontend Production Bundle** | Vite 5.4.21 optimized bundle | `npm.cmd run build` | Built `dist/index.html` (`15.75 kB` CSS, `376.71 kB` JS) cleanly |
| **SPA Route Refresh Check** | `frontend/server.mjs` fallback on port `4173` | `node server.mjs` + HTTP probes | `/login`, `/register`, `/student/results/15` -> **HTTP 200** with root HTML |
| **Live Full-Stack MySQL + Playwright Verification** | Localhost `:8080` + `:5173` + MySQL `exam_platform` across `1280x800` & `390x844` | Browser E2E + API checks | Dynamic registration (`CSE-2026-LIVE`), 10-question exam (`testId=17`) start/save/review/refresh-resume/submit, Faculty bulk evaluate + publish + analytics bars, Student result detail & explanations, Admin mobile drawer/header (`y=14.8px`, 0 console/network failures) — **All Verified** |

---

## 2. Cloud Deployment Status (Railway)

- **Current Cloud Deployment State:** **Paused cleanly before external Railway provisioning / GitHub push (pending user login & billing authorization).**
- **Reason Stopped Safely:**
  - `railway` CLI is not installed in this environment (`RAILWAY_CLI_NOT_INSTALLED`).
  - No Railway account token, GitHub-to-Railway OAuth connection, or billing authorization exists in this session.
  - Per project instructions, Git changes have **not** been committed or pushed to GitHub without explicit approval.
- **Pre-Configured Railway Artifacts Ready in Repo:**
  - Root Backend: [`railway.toml`](railway.toml) (`mvn clean package -DskipTests=false`, `java -jar target/exam-platform-0.0.1-SNAPSHOT.jar`, healthcheck `/actuator/health`), [`nixpacks.toml`](nixpacks.toml) (pins `jdk21` & `maven`), [`application.yml`](src/main/resources/application.yml) (`server.port: ${PORT:8080}`).
  - Frontend SPA: [`frontend/railway.toml`](frontend/railway.toml) (`npm run build`, `npm start`), [`frontend/server.mjs`](frontend/server.mjs) (serves `dist/` on `$PORT` with React Router SPA fallback).
  - Detailed Setup Steps: [`RAILWAY_DEPLOYMENT_GUIDE.md`](RAILWAY_DEPLOYMENT_GUIDE.md).

---

## 3. Expected Railway Costs & Required User Authorizations

1. **Expected Railway Plan & Cost Estimate:**
   - Railway offers a **Trial Plan** (typically limited-time / up to \$5 usage credit for eligible accounts) and a **Hobby Plan (\$5/month base subscription)** with pay-as-you-go resource usage.
   - Running 3 lightweight services (**MySQL + Spring Boot Java 21 + Node static SPA**) on Railway Hobby typically costs roughly **\$5–\$10/month** depending on memory/CPU uptime; idle trial accounts stop once trial credits or windows expire. Review exact pricing/quotas in your Railway billing dashboard before upgrading.
2. **Exact Steps Required From You to Complete Cloud Deployment:**
   1. Review and approve the local Git commit & push to `https://github.com/JanusJenin/HCL` (`main`).
   2. Log in to **Railway** (`https://railway.app`), authorize GitHub access to `JanusJenin/HCL`, and confirm Trial / Hobby billing preferences.
   3. Provision **Service 1 (MySQL)** and collect Railway reference variables (`MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, `MYSQLPASSWORD`).
   4. Provision **Service 2 (Backend — Root `/Project`)** with private `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, a new random 256-bit Base64 `JWT_SECRET`, and temporary `CORS_ALLOWED_ORIGINS`, then generate its HTTPS domain (`https://<backend>.up.railway.app`).
   5. Provision **Service 3 (Frontend — Root `/Project/frontend`)** with `VITE_API_BASE_URL=https://<backend>.up.railway.app` set **before** build, generate its HTTPS domain (`https://<frontend>.up.railway.app`), and update Backend `CORS_ALLOWED_ORIGINS` to that exact HTTPS frontend origin.

---

## 4. Known Limitations
- **Railway Cloud Deployment Pending Manual Authorization:** Railway CLI is not installed locally and no Railway account, GitHub OAuth grant, or billing plan is linked to this environment, so public HTTPS production URLs are not yet provisioned.
- **Railway Demo Bootstrap:** A fresh production Railway MySQL database initializes with Flyway `V1`–`V4` tables and seeded roles (`ADMIN`, `FACULTY`, `STUDENT`), so an initial Admin user (via `ADMIN_BOOTSTRAP_EMAIL` / `ADMIN_BOOTSTRAP_PASSWORD`), an active Academic Batch, and a 10+ question demonstration exam must be configured after first deploy.
- **Assessment Scope:** Objective question types (`MCQ`, `MULTI_SELECT`, `TRUE_FALSE`) are supported; subjective free-text grading, browser webcam/tab proctoring, and automated email notifications are out of scope for this release.
