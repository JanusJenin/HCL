# Project Overview — JFS-03 Online Examination & Assessment Platform

## Objectives
1. Provide a secure, role-based REST API platform for **Admin**, **Faculty**, and **Student** users.
2. Enable faculty to manage multi-type question banks (`MCQ`, `MULTI_SELECT`, `TRUE_FALSE`), build multi-section examinations, schedule active windows, assign batches, publish results, and export analytics.
3. Enable students to attend timed examinations with 30-second autosave, refresh/disconnect resume, server-side deadlines, automatic expiry submission, and post-publication answer reviews.

## Modules
| Module | Responsibility | Status |
| :--- | :--- | :--- |
| `user` | Roles, accounts, batches, student/faculty profiles | Phase 2 Entities & Repositories Done |
| `auth` & `security` | Registration, JWT login/logout, BCrypt, RBAC | Planned (Phase 3) |
| `question` | Sealed `Question` model, Factory, CRUD, CSV import | Phase 2 Entities Done; APIs Planned (Phase 4) |
| `test` | Test builder, sections, randomization, batch assignment | Phase 2 Entities Done; APIs Planned (Phases 5–6) |
| `attempt` | Start, 30s autosave, resume, server timer, auto-submit | Phase 2 Entities Done; APIs Planned (Phases 7–9) |
| `result` | Scoring strategies, publishing, analytics, CSV export | Phase 2 Entities Done; APIs Planned (Phases 10–12) |
