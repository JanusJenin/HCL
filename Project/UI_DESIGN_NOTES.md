# UI/UX Design Notes — Online Examination & Assessment Platform

## 1. Visual Identity & Design Tokens (`frontend/src/styles/index.css`)
- **Theme:** Academic Enterprise (high-contrast midnight slate navigation anchored on `#0f172a` -> `#111c33` paired with a clean cool canvas `#f8fafc` and crisp white elevated cards `#ffffff`).
- **Accent & Semantic Palette:**
  - **Primary Accent:** Royal Indigo (`#4338ca`, hover `#3730a3`, tint `#eef2ff`)
  - **Success / Answered / Published:** Emerald (`#059669`, tint `#ecfdf5`)
  - **Warning / Draft / Pending:** Amber (`#d97706`, tint `#fffbeb`)
  - **Danger / Failed / Urgent Timer:** Crimson (`#dc2626`, tint `#fef2f2`)
  - **Mark for Review:** Violet (`#7c3aed`, tint `#f5f3ff`)
- **Typography (`frontend/index.html`):**
  - Display headings & KPI figures: `Plus Jakarta Sans` (`600–800`) with tight `-0.015em` tracking and `tabular-nums`.
  - Body & controls: `Inter` (`400–700`).
  - Countdown timer & codes: `JetBrains Mono` (`500–700`).

## 2. Structural & Interactive Highlights
- **Authentication & Registration (`LoginPage.jsx`, `RegisterPage.jsx`):**
  - Shared branded glass card treatment (`.auth-card`, `.auth-card-wide`, `.auth-brand-pill`, `.auth-trust-note`).
  - Public registration replaces manual batch-code typing with a live `<select>` dropdown fetched from `GET /api/v1/auth/batches` (`CSE Live Batch (CSE-2026-LIVE)`), auto-populates read-only Department (`CSE • 2025-2026`), and clearly warns & disables submission if no active batches exist.
- **Role-Based App Shell (`AppLayout.jsx`):**
  - Fixed midnight-slate sidebar on desktop (`264px`) with active left accent indicator, avatar initials chip, role/email footer, and translucent sticky topbar.
  - Responsive off-canvas drawer below `960px` with Backdrop dismiss and single-line ellipsis topbar verified on `390x844` mobile viewports without clipping or horizontal overflow.
- **Authoring Readiness & Analytics Progress Bars:**
  - `FacultyTestDetailPage.jsx` renders a live **`Publish Readiness (Minimum 10 Questions)`** meter (`progress-track`, amber below 10, emerald at `>= 10`) alongside inline banners and client+server validation blocks.
  - `FacultyAnalyticsPage.jsx` and `StudentResultDetailPage.jsx` add real-time proportional progress meters on Section-Wise Performance, Question Difficulty Index, and Student Overall Score Breakdown (no invented or placeholder statistics).
  - `QuestionPalette.jsx` inside `ExamAttemptPage.jsx` embeds a live completion progress bar tracking answered questions vs. total exam questions alongside color-coded Answered (green), Review (purple), and Current (indigo focus ring) tiles.
