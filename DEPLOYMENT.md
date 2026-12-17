# Deployment Guide — Render (Backend) + Vercel (Frontend)

## Architecture
- **Backend (Render)**: Java 21 Spring Boot API built via [Dockerfile](Dockerfile) / [render.yaml](render.yaml).
- **Frontend (Vercel)**: Static web UI located in `src/main/resources/static/` (configured via `src/main/resources/static/vercel.json` and `src/main/resources/static/js/config.js`).

---

## Step 1: Push `job-recommendation` to its own GitHub Repository
Initialize a dedicated Git repository inside the project folder (do not push from your home directory) and push to GitHub:
```powershell
cd "c:\Users\kirub\OneDrive\Attachments\Desktop\job recommendation system"
git init
git add .
git commit -m "CareerAI job recommendation system ready for Render and Vercel"
git branch -M main
git remote add origin https://github.com/<YOUR_USERNAME>/<YOUR_REPO_NAME>.git
git push -u origin main
```

---

## Step 2: Deploy Backend & PostgreSQL Database on Render
1. In Render Dashboard, click **New + -> PostgreSQL** (Free tier) and copy its **Internal Database URL** (for a Web Service in the same region) or **External Database URL**.
2. Create or open your **Web Service** (`Docker`, root directory empty since `Dockerfile` is at repo root, Health Check Path `/api/health`).
3. Set **Environment Variables** on the Render Web Service:
   - `GOOGLE_API_KEY` = *(your Google Gemini API key — never commit this to GitHub)*
   - `DATABASE_URL` = *(your Render PostgreSQL connection URL — required so user accounts, saved profiles, and parsed resume summaries persist across Render restarts)*
   - `CORS_ALLOWED_ORIGINS` = `https://*.vercel.app,http://localhost:*`
4. Trigger **Manual Deploy -> Deploy latest commit** and wait for `Live` (`https://job-recommendation-1oj9.onrender.com/api/health` returning `{"status":"UP"}`).

> Note: Locally without `DATABASE_URL`, Spring Boot uses a file-backed H2 database under `./data/careerai-db` (excluded via `.gitignore`). In production on Render, always set `DATABASE_URL` to PostgreSQL because Render's container filesystem is ephemeral.

---

## Step 3: Connect Frontend to Render & Deploy on Vercel
1. `src/main/resources/static/js/config.js` is configured with your Render backend URL:
   ```js
   window.APP_CONFIG = {
       API_BASE_URL: "https://job-recommendation-1oj9.onrender.com"
   };
   ```
2. Commit and push changes to GitHub (`main`).
3. In Vercel Dashboard (`careerai-job-recommendation`), connect `kirubasriM/job-recommendation` with **Root Directory** = `src/main/resources/static` and **Framework Preset** = `Other` (no build command), then **Redeploy**.
4. In Vercel **Settings -> Deployment Protection**, disable Vercel Authentication (or restrict to Preview Deployments) so production pages work on desktop and mobile browsers without prompting for a Vercel login.
5. Open your live Vercel URL, create an account, upload a PDF/DOCX resume, save your profile, and test AI job recommendations!
