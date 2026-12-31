# Free Cloud Deployment Guide (Neon + Render + Vercel)

Deploy the entire Wedding Gift Management System for **\$0/month** so any computer with a web browser (no Java, Node, or dev tools installed) can run the Operator Desk and Second Monitor Display.

---

## Step 1: Push Project to GitHub

Commit and push this repository to a GitHub repo (public or private):

```bash
git add .
git commit -m "Prepare wedding gift system for cloud deployment"
git push origin main
```

---

## Step 2: Create Free PostgreSQL Database on Neon

1. Sign up free at **https://neon.tech** (no credit card required).
2. Click **New Project**:
   - Project name: `wedding-gifts`
   - Region: **Singapore (`aws-ap-southeast-1`)** *(closest to Cambodia for lowest latency)*
3. In the Neon dashboard, click **Connect** and note your connection details:
   - **Host**: e.g. `ep-cool-pine-a123456.ap-southeast-1.aws.neon.tech`
   - **Database**: `neondb`
   - **Username**: e.g. `neondb_owner`
   - **Password**: `npg_xxxxxxxxxxxx`
4. Build your JDBC URL for Spring Boot:
   ```text
   jdbc:postgresql://<HOST>/<DATABASE>?sslmode=require
   ```
   Example:
   ```text
   jdbc:postgresql://ep-cool-pine-a123456.ap-southeast-1.aws.neon.tech/neondb?sslmode=require
   ```
   *(Spring Boot Flyway will automatically create all tables and seed the `admin` & `operator` accounts on first boot.)*

---

## Step 3: Deploy Spring Boot Backend on Render (Free)

1. Sign up free at **https://render.com** with your GitHub account.
2. Click **New + → Blueprint** and select your GitHub repository.
   - Render automatically reads [`render.yaml`](./render.yaml) (Singapore region, Docker build from `backend/Dockerfile`, 512 MB memory-tuned JVM, `/api/health` check, auto-generated `JWT_SECRET`).
3. Fill in the prompted secret environment variables:
   - `DB_URL`: `jdbc:postgresql://<YOUR_NEON_HOST>/<YOUR_NEON_DB>?sslmode=require`
   - `DB_USERNAME`: your Neon username
   - `DB_PASSWORD`: your Neon password
   - `OPERATOR_PASSWORD`: your chosen **Admin** password (username: `admin`)
   - `STAFF_OPERATOR_PASSWORD`: your chosen **Operator** password (username: `operator`)
4. Click **Apply** and wait ~3–5 minutes for the Docker image to build and start.
5. Once live, copy your backend URL, e.g.:
   ```text
   https://wedding-gift-backend.onrender.com
   ```
   Verify it works by opening `https://<your-backend>.onrender.com/api/health` — it should return `{"status":"UP",...}`.

---

## Step 4: Deploy Nuxt 3 Frontend on Vercel (Free)

1. Sign up free at **https://vercel.com** with your GitHub account.
2. Click **Add New… → Project** and import the same GitHub repository.
3. Configure project settings:
   - **Root Directory**: `frontend` *(click Edit and select `frontend`)*
   - **Framework Preset**: `Nuxt.js` *(auto-detected)*
4. Expand **Environment Variables** and add:
   - **Key**: `NUXT_PUBLIC_API_BASE`
   - **Value**: `https://<your-backend>.onrender.com` *(no trailing slash; WebSocket `wss://<your-backend>.onrender.com/ws` is derived automatically)*
5. Click **Deploy** (~1–2 minutes).
6. Once deployed, open your Vercel URL:
   - Admin / Operator Desk: `https://<your-app>.vercel.app/admin`
   - Second Monitor Display: `https://<your-app>.vercel.app/display`

*(Optional tightening: once your Vercel domain is live, update `CORS_ALLOWED_ORIGINS` in Render from `https://*.vercel.app,http://localhost:3000` to your exact Vercel URL `https://<your-app>.vercel.app`.)*

---

## Step 5: Keep Render Free Awake on Wedding Day

Render Free web services sleep after **15 minutes with no HTTP traffic** (taking ~40s to wake up). To guarantee instant response all day during the wedding:

1. Create a free account at **https://uptimerobot.com** (or **https://cron-job.org**).
2. Add an HTTP monitor:
   - **URL**: `https://<your-backend>.onrender.com/api/health`
   - **Interval**: every **5 minutes** (or 10 minutes)
3. Enable it the morning of the wedding (and pause it after the wedding if you like).

---

## Wedding Day Tips for Cloud Deployment

- **Internet backup**: Have a phone 4G hotspot ready in case venue Wi-Fi drops.
- **Sign in by role**:
  - Give reception staff the `operator` account (hides Total USD, Total KHR & Excel export).
  - Use `admin` on family phone/laptop to check live Total USD / Total KHR and export Excel.
- **Second monitor**: Open `https://<your-app>.vercel.app/display` on the second monitor and press `F11` (Windows) or `Ctrl+Cmd+F` (macOS) for full-screen mode.
- **End-of-day backup**: Log in as `admin` → `/admin/gifts` → click **Export Filtered Excel** to save a permanent `.xlsx` copy locally.
