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

## Step 2: Deploy Backend on Render
1. Sign in to https://dashboard.render.com with GitHub.
2. Click **New + -> Web Service** (or **Blueprint** using `job-recommendation/render.yaml`).
3. Connect your GitHub repo and set **Root Directory** to `job-recommendation` (if your repo root is the parent folder).
4. **Runtime**: `Docker` (uses `job-recommendation/Dockerfile`).
5. **Health Check Path**: `/api/health`.
6. **Environment Variables**:
   - `GOOGLE_API_KEY` = *(your Google Gemini API key — never commit this to GitHub)*
   - `CORS_ALLOWED_ORIGINS` = `https://*.vercel.app,http://localhost:*` (after Vercel deploys, you can tighten this to your exact Vercel URL e.g. `https://your-app.vercel.app`).
7. Click **Create Web Service** and wait for Render to report `Live`.
8. Note your Render backend URL, e.g. `https://careerai-job-recommendation-api.onrender.com`.

---

## Step 3: Connect Frontend to Render & Deploy on Vercel
1. `src/main/resources/static/js/config.js` is configured with your Render backend URL:
   ```js
   window.APP_CONFIG = {
       API_BASE_URL: "https://job-recommendation-1oj9.onrender.com"
   };
   ```
2. Commit and push that change to GitHub (`main`).
3. Sign in to https://vercel.com with GitHub -> **Add New... -> Project** (or deploy via Vercel CLI).
4. Import your GitHub repository (`kirubasriM/job-recommendation`) and set **Root Directory** to `src/main/resources/static`.
5. Framework Preset: **Other** (no build command needed). Click **Deploy**.
6. Open your live Vercel URL and test on desktop and mobile!
