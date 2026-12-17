# Project Overview — Online Examination & Assessment Platform

## Objectives
1. Provide a secure, role-based REST API and React SPA platform for **Admin**, **Faculty**, and **Student** users.
2. Enable faculty to manage multi-type question banks (`MCQ`, `MULTI_SELECT`, `TRUE_FALSE`), build multi-section examinations enforcing a minimum of 10 questions before publishing, schedule active windows, assign cohorts, publish results, and export CSV analytics.
3. Enable students to self-register into active batches via a dynamic dropdown, attend timed examinations with 30-second autosave, refresh resume, server-side deadlines, automatic expiry submission, and post-publication answer reviews.

## Modules
| Module | Responsibility | Status |
| :--- | :--- | :--- |
| `user` | Roles, accounts, academic batches, public active-batch options, student/faculty profiles | Complete & Verified |
| `auth` & `security` | Registration, JWT login/logout (`tokenVersion`), BCrypt, rate limiting, RBAC, CORS & headers | Complete & Verified |
| `question` | Sealed `Question` model, `QuestionFactory`, CRUD, filters, tags, 12-column CSV bulk import | Complete & Verified |
| `test` | Multi-section test builder, 10-question minimum publish validation, randomization, batch/student assignment | Complete & Verified |
| `attempt` | Start, persisted randomization, 30s dirty-only autosave, resume, server timer, lock-safe & scheduled auto-submit | Complete & Verified |
| `result` | `ScoringStrategy`, bulk evaluation, transactional publishing, `ResultReport` Builder analytics, RFC 4180 CSV export | Complete & Verified |
| `frontend` | React 18 + Vite 5 role-based portal, mobile drawer/table layout, `server.mjs` SPA host | Complete & Deployed |
