# Railway Production Deployment Guide — Online Examination & Assessment Platform

This guide configures the three-service production architecture on **Railway** using GitHub repository `https://github.com/JanusJenin/HCL`:

1. **MySQL Database Service** (Railway Managed MySQL)
2. **Spring Boot Backend Service** (Root directory: `/Project/backend`)
3. **React Frontend Service** (Root directory: `/Project/frontend`)

> **Important:** Never hardcode credentials or use `localhost` URLs in production variables. Backend-to-database communication uses Railway **private networking** (`mysql.railway.internal`).

---

## Step 1 — Create Project & MySQL Database Service on Railway
1. Log in to Railway and create a **New Project -> Deploy from GitHub repo** (`JanusJenin/HCL`, branch `main`). Or start with **Add Database -> MySQL**.
2. Wait for the **MySQL** service (`MySQL`) to provision cleanly.
3. Verify the Railway MySQL service exposes standard reference variables (`MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, `MYSQLPASSWORD`).

---

## Step 2 — Configure & Deploy Spring Boot Backend (`/Project/backend`)
1. Add a new service from GitHub repo `JanusJenin/HCL` (`main`).
2. In **Settings -> Source**, set **Root Directory** to:
   ```text
   /Project/backend
   ```
3. Verify build & start settings (pre-configured via `Project/backend/nixpacks.toml` and `Project/backend/railway.toml`):
   - **Build Command:** `mvn clean package -DskipTests=false`
   - **Start Command:** `java -jar target/exam-platform-0.0.1-SNAPSHOT.jar`
   - **Healthcheck Path:** `/actuator/health`
   - **Port:** Automatically reads Railway's injected `PORT` (`server.port: ${PORT:8080}` in `application.yml`).
4. Under **Variables**, configure the exact required variables (using Railway variable references for private MySQL networking):
   ```text
   DB_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   DB_USERNAME=${{MySQL.MYSQLUSER}}
   DB_PASSWORD=${{MySQL.MYSQLPASSWORD}}
   JWT_SECRET=<generate-a-strong-random-32+-byte-base64-secret>
   CORS_ALLOWED_ORIGINS=https://your-temp-origin.example
   ```
   *(Optional first-run admin bootstrap: temporarily set `ADMIN_BOOTSTRAP_EMAIL` and `ADMIN_BOOTSTRAP_PASSWORD` on initial deploy if no admin exists yet, then remove those two bootstrap variables once created.)*
5. Generate a **Public Domain** under **Settings -> Networking** (for example `https://<backend-domain>.up.railway.app`).
6. Verify deployment health:
   - Open `https://<backend-domain>.up.railway.app/actuator/health` -> expects `{"status":"UP"}`.
   - Open `https://<backend-domain>.up.railway.app/swagger-ui/index.html` -> confirms Flyway `V1`–`V4` applied cleanly on fresh MySQL and Swagger loads.

---

## Step 3 — Configure & Deploy React Frontend (`/Project/frontend`)
1. Add a third service from the same GitHub repo `JanusJenin/HCL` (`main`).
2. In **Settings -> Source**, set **Root Directory** to:
   ```text
   /Project/frontend
   ```
3. Verify build & start settings (pre-configured via `Project/frontend/railway.toml` and `Project/frontend/server.mjs`):
   - **Build Command:** `npm run build`
   - **Output Directory:** `dist`
   - **Start Command:** `npm start` (`node server.mjs`, serving `dist/` with React Router SPA fallback to `index.html` on direct route refresh!)
4. Under **Variables**, set **BEFORE triggering the production build** (Vite bakes `VITE_*` variables at build time):
   ```text
   VITE_API_BASE_URL=https://<backend-domain>.up.railway.app
   ```
   *(Replace `<backend-domain>.up.railway.app` with your actual Step 2 HTTPS backend URL. Never use `http://localhost:8080` here.)*
5. Generate a **Public Domain** for the frontend service (for example `https://<frontend-domain>.up.railway.app`).

---

## Step 4 — Lock Backend CORS to the Actual Frontend Domain
1. Go back to your **Backend Service -> Variables**.
2. Update `CORS_ALLOWED_ORIGINS` to your exact deployed frontend HTTPS origin (no trailing slash, no wildcard `*`):
   ```text
   CORS_ALLOWED_ORIGINS=https://<frontend-domain>.up.railway.app
   ```
3. Redeploy the backend service cleanly so the updated origin takes effect.

---

## Step 5 — Post-Deployment Verification Checklist
1. Open `https://<frontend-domain>.up.railway.app/login` and refresh the page directly -> confirms SPA fallback returns HTTP `200` (no 404).
2. Test `/register` or `/login` (ADMIN, FACULTY, STUDENT) -> confirms zero CORS or `localhost` API calls in browser DevTools.
3. Verify `/actuator/health` returns `UP` and Swagger UI works over HTTPS.
