# HCL Jury Demonstration Guide — Online Examination & Assessment Platform

Use this step-by-step runbook to start the complete application on `localhost` and demonstrate the full role-based examination lifecycle live in your browser.

---

## 1. How to Start the Complete Application (Windows PowerShell)

Open **PowerShell** inside `C:\Users\JANUS JENIN A\Documents\HCL\Project` and run:

```powershell
powershell -ExecutionPolicy Bypass -File .\start-local.ps1
```

This single script automatically:
1. Checks that Windows MySQL service `MySQL2610` is running (and starts it if stopped).
2. Launches the **Spring Boot backend** (`mvn spring-boot:run`) and waits for `/actuator/health` -> `UP`.
3. Launches the **React Vite frontend** (`npm.cmd run dev`) on port `5173`.
4. Tracks only the started PIDs in `.local-run/pids.json`.

*(Alternative two-terminal startup: Terminal 1 -> `mvn spring-boot:run` in `Project\`; Terminal 2 -> `npm.cmd run dev` in `Project\frontend`.)*

---

## 2. Verified Localhost URLs
*(Active while the local application is running)*
- **Frontend Portal:** http://localhost:5173
- **Student Registration:** http://localhost:5173/register
- **Backend API Base:** http://localhost:8080
- **Swagger / OpenAPI UI:** http://localhost:8080/swagger-ui/index.html
- **Backend Health Check:** http://localhost:8080/actuator/health

---

## 3. Verified Demo Accounts & Active Batch Code

- **Active Sample Batch Code:** `CSE-2026-LIVE` (`CSE Live Batch`, Department: `CSE`, Active: `true`)

| Role | Email | Password | Profile Details |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `p12.admin@examplatform.local` | `P12AdminPass!2026` | Platform Administrator |
| **FACULTY** | `jury.faculty@examplatform.local` | `JuryPass!2026` | Prof. Jury Faculty (`JURY-FAC-001`, CSE) |
| **STUDENT** | `jury.student@examplatform.local` | `JuryPass!2026` | Jury Demo Student (`JURY-CSE-001`, `CSE-2026-LIVE`) |

---

## 4. Step-by-Step Jury Demonstration Sequence

### Part A — Dynamic Student Registration (`/register`)
1. Open http://localhost:5173/register.
2. Enter a **new unique email** and **unique roll number** (for example `student.demo1@examplatform.local` and `CSE-DEMO-101`).
3. Choose **`CSE Live Batch (CSE-2026-LIVE)`** from the **Academic Batch** `<select>` dropdown — notice inactive cohorts are hidden and **Department (`CSE • 2025-2026`)** auto-populates read-only.
4. Set Semester `6` and an 8+ character password, then click **Create Student Account** -> automatically registers, assigns `STUDENT` role + `CSE-2026-LIVE` batch in MySQL, and logs into `/student`.
5. **Sign Out** cleanly from the sidebar footer.

### Part B — Admin Overview & Batch/User Management
1. Sign in at http://localhost:5173/login with `p12.admin@examplatform.local` / `P12AdminPass!2026`.
2. Show the **Administrator Overview** metrics (`/admin`).
3. Open **Batch Management** (`/admin/batches`) -> show **`CSE-2026-LIVE`** (`ACTIVE`) and explain how Admins create/activate new batches (e.g., `EIE-2026-A` if another department batch is needed).
4. Open **User Management** (`/admin/users`) -> demonstrate search/role filters and account provisioning (`ADMIN` / `FACULTY` / `STUDENT`).
5. **Sign Out**.

### Part C — Faculty Question Bank, 10-Question Minimum & Test Assignment
1. Sign in as **Faculty**: `jury.faculty@examplatform.local` / `JuryPass!2026`.
2. Open **Question Bank** (`/faculty/questions`) -> inspect questions across **MCQ**, **MULTI_SELECT**, and **TRUE_FALSE** (or click **New Question** / **Import CSV** with `samples/sample_questions.csv`).
3. Open **Examinations** (`/faculty/tests`):
   - Note that **`HCL Jury Enterprise Assessment`** (`testId=17`, **10 questions across 2 sections: 5 MCQ, 3 MULTI_SELECT, 2 TRUE_FALSE**, `20.00` total marks, negative marking enabled) is pre-published and assigned to **`CSE-2026-LIVE`**.
   - Every new `DRAFT` examination displays a **`current / 10 min`** readiness meter and enforces a **minimum of 10 questions** before publishing (attempts to publish `< 10` questions are blocked in both UI and backend with HTTP `400`).
   - To create another live exam on stage: click **Create Examination**, set **Start Time earlier than now** for immediate access, add sections and **10+ questions**, click **Publish Test** -> select **`CSE Live Batch (CSE-2026-LIVE)`** and click **Assign Selected**.
4. **Sign Out**.

### Part D — Student Exam Attendance, Autosave, Resume & Submission
1. Sign in as your **newly registered Student** (from Part A) or `jury.student@examplatform.local` / `JuryPass!2026`.
2. On **My Examinations** (`/student`), locate the active assigned examination and click **View Instructions & Start** -> **Begin Examination Now**.
3. On the distraction-free examination screen (`/student/exam/:attemptId`):
   - Highlight the live server-driven countdown timer (`[role="timer"]`) and **Question Palette**.
   - Select an answer and click **Save Answer** (shows `Saved` timestamp; periodic 30s dirty-only autosave also runs automatically).
   - Toggle **Mark for Review** on a question (palette button turns purple).
   - Refresh the browser (`F5`) -> demonstrate **Resume** restores all saved answers, review marks, and server remaining time without altering question order.
   - Click **Submit Exam** -> verify Answered/Unanswered counts in the confirmation modal -> confirm **Submit Examination**.
4. Check **Attempt History** (`/student/history`) -> shows `SUBMITTED`. **Sign Out**.

### Part E — Faculty Evaluation, Publishing, Analytics & CSV Export
1. Sign back in as **Faculty** (`jury.faculty@examplatform.local` / `JuryPass!2026`).
2. Open the test in **Examinations -> Configure** -> click **Bulk Evaluate** -> click **Publish Results**.
3. Open **Results & Analytics** (`/faculty/results`) -> click **Review** to show question-wise evaluation and answer keys.
4. Click **Analytics** -> show pass rate, topper rankings, section performance, question difficulty index, and click **Results CSV** to download the UTF-8 CSV report. **Sign Out**.

### Part F — Student Published Result & Answer Review + RBAC Proof
1. Sign in as the **Student** -> open **Published Results** (`/student/results`) -> click **View Review** to display score, percentage, `PASSED`/`FAILED` badge, correct-answer highlights, and explanations.
2. *(Optional RBAC proof)* Try browsing directly to `/admin/users` while signed in as Student or Faculty -> renders **Access Denied (403)**.

---

## 5. How to Stop the Application

Run inside `C:\Users\JANUS JENIN A\Documents\HCL\Project`:

```powershell
powershell -ExecutionPolicy Bypass -File .\stop-local.ps1
```

This stops only the local Spring Boot and Vite processes started by `start-local.ps1` and leaves `MySQL2610` intact.

---

## 6. Known Limitations
- Creating a brand-new test via **Create Examination** defaults **Start Time** to `now + 5 minutes`; adjust Start Time to current time (or a couple minutes earlier) if you want students to start the test immediately during a live demo.
- Authentication rate limiting is single-node in-memory (`app.security.rate-limit`), and local demo runs over HTTP (`localhost`); production cloud deployment requires HTTPS/TLS (see `RAILWAY_DEPLOYMENT_GUIDE.md`).
- Large external multi-hundred-user stress/load benchmarking has not been performed.
