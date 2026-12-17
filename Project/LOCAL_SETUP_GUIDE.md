# Local Setup & Startup Guide — Online Examination & Assessment Platform (Windows)

Follow this step-by-step guide to run the Spring Boot backend, React Vite frontend, and MySQL database on your Windows PC.

---

## 1. Prerequisites
- **Java 21 (JDK 21)**
- **Apache Maven 3.9+** (`mvn`)
- **MySQL Server** (Windows service named `MySQL2610`, running on port `3306`)
- **Node.js LTS + npm**

---

## 2. One-Time Environment File Setup

### Backend (`Project/backend/.env`)
1. Copy `backend/.env.example` to `backend/.env` inside `C:\Users\JANUS JENIN A\Documents\HCL\Project\backend`.
2. Fill in your local MySQL password and JWT secret (never share or commit `.env`):
   - `DB_URL` (`jdbc:mysql://localhost:3306/exam_platform?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`)
   - `DB_USERNAME` (`root`)
   - `DB_PASSWORD` (your local MySQL root password)
   - `JWT_SECRET` (a strong 32+ byte Base64 secret)
   - `CORS_ALLOWED_ORIGINS` (`http://localhost:3000,http://localhost:5173,http://127.0.0.1:5173`)
   - SMTP variables required for Email OTP verification (`MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM`, `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS`) — see `backend/.env.example` for example syntax without committing secrets.

### Frontend (`Project/frontend/.env`)
1. Copy `frontend/.env.example` to `frontend/.env` (`start-local.ps1` does this automatically if missing).
2. Confirm it contains:
   ```env
   VITE_API_BASE_URL=http://localhost:8080
   ```

---

## 3. One-Command Startup & Shutdown

Open **PowerShell** inside `C:\Users\JANUS JENIN A\Documents\HCL\Project`:

### Start Everything
```powershell
powershell -ExecutionPolicy Bypass -File .\start-local.ps1
```
What this script does:
1. Checks if Windows service `MySQL2610` is running (and attempts to start it if stopped).
2. Starts the Spring Boot backend (`mvn spring-boot:run`) and waits until `http://localhost:8080/actuator/health` reports `UP`.
3. Starts the React Vite dev server (`npm.cmd run dev`) and waits until `http://localhost:5173` responds `200 OK`.
4. Stores the started process IDs in `.local-run/pids.json` so both services stay running cleanly in the background.

### Stop Only the Application Processes
```powershell
powershell -ExecutionPolicy Bypass -File .\stop-local.ps1
```
This stops only the Spring Boot and Vite process trees launched by `start-local.ps1` without touching unrelated apps or `MySQL2610`.

---

## 4. Local Application URLs
- **Frontend UI:** http://localhost:5173
- **Backend API:** http://localhost:8080
- **Swagger UI:** http://localhost:8080/swagger-ui/index.html
- **Backend Health:** http://localhost:8080/actuator/health

---

## 5. Manual Two-Terminal Startup (Alternative)
If you prefer separate visible terminals:

**Terminal 1 (Backend):**
```powershell
cd "C:\Users\JANUS JENIN A\Documents\HCL\Project\backend"
mvn spring-boot:run
```

**Terminal 2 (Frontend):**
```powershell
cd "C:\Users\JANUS JENIN A\Documents\HCL\Project\frontend"
npm.cmd run dev
```

*(Always keep the backend running on port `8080` before using Login or Student Registration on `http://localhost:5173`, otherwise Axios will display a backend connection error.)*

---

## 6. Common Troubleshooting
- **"MySQL2610" fails to start (`Access denied`):** Right-click PowerShell -> **Run as Administrator**, or open `services.msc` and start `MySQL2610`.
- **"Port 8080 / 5173 is already in use":** Run `.\stop-local.ps1` first (or close any older `mvn` / `vite` terminal window).
- **PowerShell `npm` script policy error:** Use `npm.cmd` instead of `npm` (`npm.cmd run dev`, `npm.cmd test`, `npm.cmd run build`), or run `start-local.ps1` with `-ExecutionPolicy Bypass`.
- **"Cannot reach backend server" / CORS error:** Ensure you open `http://localhost:5173` (or `http://127.0.0.1:5173`), wait ~10 seconds for Spring Boot `/actuator/health` to become `UP`, and verify `CORS_ALLOWED_ORIGINS` in root `.env` includes `http://localhost:5173`.
