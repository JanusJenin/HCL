# Online Examination & Assessment Platform

A web application for creating and conducting online examinations. It has separate Admin, Faculty and Student areas.

## Features

- Admin manages users, faculty accounts and academic batches.
- Faculty creates questions, builds examinations and assigns them to students or batches.
- Students attend timed examinations and can resume after refreshing the page.
- Answers are saved during an examination and expired attempts are submitted automatically.
- Faculty evaluates attempts, publishes results and downloads reports.
- Role-based access control protects each area of the application.

## Technology

- **Backend:** Java 21, Spring Boot 3.4.2, Spring Security, JWT and Maven
- **Frontend:** React 18, Vite, React Router and Axios
- **Database:** MySQL with Flyway migrations
- **Testing:** JUnit 5, Mockito, MockMvc, Vitest and React Testing Library
- **Hosting:** Railway

## Project Structure

```text
Project/
├── backend/       Spring Boot API and database migrations
├── frontend/      React application
├── samples/       Sample question import CSV
├── .gitignore
├── README.md
├── API_DOCUMENTATION.md
├── ARCHITECTURE.md
├── DATABASE_DESIGN.md
├── DEPLOYMENT.md
├── TESTING_GUIDE.md
├── HCL_JURY_DEMO_GUIDE.md
├── start-local.ps1
└── stop-local.ps1
```

## Run Locally (Windows)

Requirements: JDK 21, Maven, Node.js and a running local MySQL server.

1. Copy `backend/.env.example` to `backend/.env` and add your local database settings and JWT secret.
2. Copy `frontend/.env.example` to `frontend/.env`. Set `VITE_API_BASE_URL=http://localhost:8080`.
3. From this folder, run:

```powershell
powershell -ExecutionPolicy Bypass -File .\start-local.ps1
```

4. Open the frontend at http://localhost:5173.

To stop the application:

```powershell
powershell -ExecutionPolicy Bypass -File .\stop-local.ps1
```

The scripts start and stop the application processes. They do not delete or reset the MySQL database.

## Useful Local URLs

- Frontend: http://localhost:5173
- Backend: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- Health: http://localhost:8080/actuator/health

## Live Deployment

- [Student and role portal](https://frontend-production-b262781e.up.railway.app/login)
- [Admin login](https://frontend-production-b262781e.up.railway.app/admin/login)
- [Faculty login](https://frontend-production-b262781e.up.railway.app/faculty/login)
- [Student login](https://frontend-production-b262781e.up.railway.app/student/login)
- [Backend API](https://backend-production-6d48ffbc.up.railway.app)
- [Swagger UI](https://backend-production-6d48ffbc.up.railway.app/swagger-ui/index.html)

See [DEPLOYMENT.md](DEPLOYMENT.md) for hosting configuration and the latest verified deployment status. The jury walkthrough is in [HCL_JURY_DEMO_GUIDE.md](HCL_JURY_DEMO_GUIDE.md).

## Tests

Run backend tests from `backend/`:

```powershell
mvn clean test
```

Run frontend tests and build from `frontend/`:

```powershell
npm.cmd test
npm.cmd run build
```

The latest recorded automated results in the project documentation are 51 backend tests and 16 frontend tests passing. Run the commands above to verify the current checkout.

## Current Scope

Automatic evaluation supports MCQ, multiple-select and true/false questions. Essay grading and webcam-based proctoring are not included.
