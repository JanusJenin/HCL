# Online Examination & Assessment Platform — React Frontend

Single-page React + Vite frontend (`ES6+`, JavaScript) connecting to the Online Examination & Assessment Platform Spring Boot REST backend (`http://localhost:8080`).

## Technology Stack
- **React 18** + **React DOM** (`18.3.1`)
- **Vite** (`5.4.21` / `@vitejs/plugin-react`) on port `5173`
- **React Router DOM v6** for role-based navigation and protected routes
- **Axios** with Bearer JWT interceptor and global `401` handling
- **Lucide React** icons & custom **CSS3** responsive dashboard/exam theme
- **Vitest + React Testing Library + jsdom** for automated frontend unit & component tests

## Environment Setup
1. Copy `.env.example` to `.env`:
   ```env
   VITE_API_BASE_URL=http://localhost:8080
   ```
   `.env` and `.env.*` are gitignored via `frontend/.gitignore`.

2. Install dependencies inside `frontend/`:
   ```bash
   npm install
   ```
   > **Windows PowerShell note:** If PowerShell execution policy restricts `npm.ps1`, run `npm.cmd` instead (for example `npm.cmd run dev`, `npm.cmd run build`, `npm.cmd test`).

## Available Scripts
- **Run development server (`http://localhost:5173`):**
  ```bash
  npm run dev
  ```
- **Run automated unit & component tests:**
  ```bash
  npm test
  ```
- **Build production bundle (`dist/`):**
  ```bash
  npm run build
  ```
- **Preview production bundle (`http://localhost:5173`):**
  ```bash
  npm run preview
  ```

## Implemented Modules & Routes
- **Authentication & Profile (`/login`, `/register`, `/profile`)**
  - JWT stored in `sessionStorage` (`exam_platform_access_token`) with `/api/v1/users/me` verification on app mount and login.
  - Self-registration for `STUDENT` accounts; logout via `POST /api/v1/auth/logout`; password change and profile updates.
- **Admin Portal (`/admin`, `/admin/users`, `/admin/batches`)**
  - Role summary metrics, paginated user directory & search, create `ADMIN`/`FACULTY`/`STUDENT` accounts, enable/disable accounts, edit profiles, and create/update student batches.
- **Faculty Portal (`/faculty`, `/faculty/questions`, `/faculty/tests`, `/faculty/tests/:testId`, `/faculty/results`, `/faculty/analytics`)**
  - Question bank CRUD (`MCQ`, `MULTI_SELECT`, `TRUE_FALSE`), keyword/type/difficulty/tag filters, and CSV bulk upload with row-level import summary.
  - Test creation, **Edit Draft** (`PUT /api/v1/tests/{id}`), scheduling, section management, test-question configuration (`marks` / `negativeMarks`), student/batch assignment, and lifecycle transitions (`PUBLISH` / `CLOSE`).
  - Attempt evaluation (single & bulk), result filtering/review modal, transactional publishing (`POST /api/v1/tests/{testId}/results/publish`), test analytics (overall KPIs, paginated topper ranking, section breakdown, question difficulty index), and authenticated UTF-8 CSV report downloads (`results`, `toppers`, `questions`, `sections`).
- **Student Portal (`/student`, `/student/exam/:attemptId`, `/student/history`, `/student/results`, `/student/results/:resultId`)**
  - Assigned tests dashboard (`START`, `RESUME`, status indicators) and distraction-free examination workspace (`ExamAttemptPage`) featuring server-authoritative countdown (`/timer` sync every 15s and on window focus + 1s display tick), 30-second dirty-only autosave, immediate save/clear/mark-for-review, question palette, confirmation modal, manual submission, and `AUTO_SUBMITTED` expiry handling.
  - Published results list, question-wise post-publication review (when permitted by the backend), and attempt history.

## Known Limitations
- Backend auth rate limiting is in-memory single-node; in clustered production deployments, front the API with distributed rate limiting and HTTPS/TLS termination.
- React Router v6 logs non-blocking v7 future-flag console warnings in Vitest/dev logs; all routes behave identically in v6.
- Browser UI toast auto-hide duration is time-based (4.5s) and dismissible cleanly via the close button.
