# Deployment and Local Setup

## Live Application

The application is hosted on Railway.

| Service | URL |
|---|---|
| Frontend | https://frontend-production-b262781e.up.railway.app |
| Backend | https://backend-production-6d48ffbc.up.railway.app |
| Swagger UI | https://backend-production-6d48ffbc.up.railway.app/swagger-ui/index.html |
| Backend health | https://backend-production-6d48ffbc.up.railway.app/actuator/health |

The Railway project has three services: MySQL, backend and frontend.

## Service Configuration

- **Backend root directory:** `/Project/backend`
- **Frontend root directory:** `/Project/frontend`
- **Database:** Railway MySQL, accessed by the backend over Railway's private network.
- **Backend build:** `mvn clean package -DskipTests=false`
- **Backend start:** `java -jar target/exam-platform-0.0.1-SNAPSHOT.jar`
- **Backend health check:** `/actuator/health`
- **Frontend build:** `npm run build`
- **Frontend start:** `npm start`

The frontend uses `VITE_API_BASE_URL` at build time. Set it to the backend's public HTTPS URL before building the frontend.

## Backend Environment Variables

Configure these in the hosting provider's private variable settings. Do not put real values in this file or commit them.

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `CORS_ALLOWED_ORIGINS`
- `MAIL_HOST`
- `MAIL_PORT`
- `MAIL_USERNAME`
- `MAIL_PASSWORD`
- `MAIL_FROM`
- `MAIL_SMTP_AUTH`
- `MAIL_SMTP_STARTTLS`

The database URL should use Railway's private MySQL connection details. `CORS_ALLOWED_ORIGINS` should contain the exact frontend origin, without a trailing slash. Bootstrap administrator variables, if used for initial setup or recovery, should be removed after the account is confirmed.

## Frontend Environment Variable

Set:

```env
VITE_API_BASE_URL=https://backend-production-6d48ffbc.up.railway.app
```

For local development, use `http://localhost:8080` instead.

## Local Setup (Windows)

Requirements:
- JDK 21
- Maven
- Node.js and npm
- MySQL running locally

1. Copy `backend/.env.example` to `backend/.env` and configure the local database username, password, URL and JWT secret.
2. Copy `frontend/.env.example` to `frontend/.env`.
3. Set `VITE_API_BASE_URL=http://localhost:8080`.
4. Open PowerShell in the `Project` folder and run:

```powershell
powershell -ExecutionPolicy Bypass -File .\start-local.ps1
```

Open http://localhost:5173. The backend runs on port 8080.

To stop the application:

```powershell
powershell -ExecutionPolicy Bypass -File .\stop-local.ps1
```

The stop script stops only the application processes started by the start script. It does not delete the database.

## Deployment Status

Last checked on **17 December 2026**:

- The existing Railway frontend and backend were responding successfully.
- The backend health endpoint and Swagger page returned HTTP 200.
- The production database was still at Flyway schema version **V4**.
- The repository contains the V5 email OTP migration and related frontend/backend changes, but those changes had **not yet been deployed** to the existing Railway services at the time of the check.
- SMTP variable names were present in Railway configuration. Actual OTP email delivery and the complete registration/verification flow had not yet been tested in production.

Therefore, do not describe email OTP as a working live production feature until V5 and the matching frontend are deployed and a real test email has been received and verified.

## Safety Notes

- Never commit `.env` files, database passwords, JWT secrets, SMTP passwords or administrator passwords.
- Do not reset or recreate the production MySQL database during deployment.
- Deploy the backend and frontend to the existing services; do not create duplicate services unless specifically required.
- After deployment, check the health endpoint, Swagger UI, frontend routes and application logs.
- Confirm the Flyway schema version before treating a database migration as complete.
