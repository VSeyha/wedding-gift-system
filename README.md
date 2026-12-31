# Wedding Gift Management System
### ប្រព័ន្ធគ្រប់គ្រងចំណងដៃអាពាហ៍ពិពាហ៍ — វ៉េត សីហា ♥ ស ណារី (Vet Seyha & Sar Nary)

A local-network, **100% offline-ready** web application for recording wedding gifts (ចំណងដៃ) and immediately displaying the latest registered guest on a second monitor in real time via WebSocket.

---

## Key Features

- **Real-time Second Monitor Display (`/display`)**: Full-screen botanical wedding display with Khmer Moul typography, automatic WebSocket sync & reconnection, **Welcome Guest** toggle mode, and one-click **"Show on Second Monitor"** from any table row.
- **Khmer Default + English Switcher**: Instant `ខ្មែរ | EN` toggle synced across tabs, with all Khmer & English fonts bundled locally (`Noto Sans Khmer`, `Moul`, `Plus Jakarta Sans`, `Cormorant Garamond`, `@mdi/font`).
- **Dual Currency & Payment Tracking**: Strict separation of **USD ($)** and **KHR (៛, whole numbers only)** plus **Cash / QR** payment tracking and **Groom / Bride** guest classification (defaults: Bride + KHR + Cash).
- **Offline Cambodia Location Autocomplete**: Instant location suggestions combining all 25 provinces, Phnom Penh khans, Svay Rieng districts, and previously saved guest locations — zero internet required.
- **Role-Based Privacy (`ADMIN` vs `OPERATOR`)**:
  - `ADMIN`: Full access including **Total USD**, **Total KHR**, financial breakdowns, and **Excel (`.xlsx`) export**.
  - `OPERATOR`: Sees guest **counts only** (Total USD, Total KHR, and Excel export are hidden in UI and blocked on backend APIs), while retaining gift registration, view, edit, soft-delete, and second-monitor controls.
- **Duplicate Protection & Soft Delete**: Idempotent `clientRequestId` UUID prevents double-submissions; soft delete preserves audit history.

---

## Architecture

- **Backend (`backend/`)**: Java 21, Spring Boot 3.4.2, Spring Web, Spring Data JPA, Spring Security (JWT + RBAC), Spring WebSocket (STOMP), Flyway (`V1`–`V3`), PostgreSQL, Apache POI (`.xlsx` export).
- **Frontend (`frontend/`)**: Nuxt 3 (SPA + Nitro Node server), Vue 3 Composition API, Vuetify 3, Pinia, Vee-Validate + Yup, `@stomp/stompjs`, TypeScript.
- **Database**: PostgreSQL (`wedding_gift_entries` & `operators`).

---

## Default Accounts

| Role | Username | Default Password | Access |
|---|---|---|---|
| **Admin** (`ADMIN`) | `admin` | `wedding2026` | Full access (including Total USD, Total KHR & Excel export) |
| **Operator** (`OPERATOR`) | `operator` | `operator2026` | Reception desk (counts only; no financial totals or Excel export) |

> **Before deployment:** Copy `.env.example` to `.env` and change `DB_PASSWORD`, `OPERATOR_PASSWORD`, `STAFF_OPERATOR_PASSWORD`, and `JWT_SECRET` (`openssl rand -base64 48`).

---

## Deployment Option A: Local Offline Machine (Recommended for Wedding Day)

Runs directly on the main wedding laptop (macOS/Linux) with **no internet required** once built.

### 1. Configure Environment (One-Time Setup)
```bash
cp .env.example .env
# Edit .env to set your custom passwords and JWT_SECRET
```

### 2. Build Production Artifacts (While Online or With Cached Deps)
```bash
./scripts/build-production.sh
```
This runs all backend tests, packages `backend/target/wedding-gift-backend-1.0.0.jar`, typechecks, and builds `frontend/.output/server/index.mjs`.

### 3. Ensure PostgreSQL is Running
```bash
# Using local Homebrew PostgreSQL:
brew services start postgresql@14

# OR using Docker for PostgreSQL only:
docker compose up -d postgres
```

### 4. Start Production Servers (Works 100% Offline)
```bash
./scripts/start-production.sh
```
This starts the compiled backend JAR (`:8080`) and Nuxt Nitro server (`:3000`), verifies health, and prints both `localhost` and your **Local Wi-Fi LAN IP** URLs for the second monitor.

### 5. Verify & Stop
```bash
./scripts/healthcheck.sh       # Verify DB, backend, frontend & display background
./scripts/stop-production.sh   # Cleanly stop both servers
```

---

## Deployment Option B: Full-Stack Docker Compose (Server / VPS / Local Docker)

Builds and runs PostgreSQL, Spring Boot backend, and Nuxt 3 frontend in isolated containers with automatic healthchecks and restart policies:

```bash
cp .env.example .env
# Edit .env with your production credentials and JWT_SECRET

docker compose up -d --build
```

Check container status and logs:
```bash
docker compose ps
docker compose logs -f backend frontend
```

Stop the stack (keeps PostgreSQL volume intact):
```bash
docker compose down
```

---

## Deployment Option C: Free Cloud Hosting (Neon + Render + Vercel)

If the wedding computer has **no dev tools installed** and you have internet/4G at the venue, you can deploy the full app for **\$0/month** using **Neon** (PostgreSQL) + **Render** (Spring Boot Docker backend via `render.yaml`) + **Vercel** (Nuxt 3 frontend).

See the step-by-step guide in **[DEPLOY_CLOUD.md](./DEPLOY_CLOUD.md)**.

---

## Screens

| Route | Purpose | Access |
|---|---|---|
| `/` | Quick Launcher | Public |
| `/login` | Admin / Operator Sign In | Public |
| `/admin` | Operator Desk (Dashboard + Gift Form + Live Preview + Recent Gifts) | Authenticated (`ADMIN` / `OPERATOR`) |
| `/admin/gifts` | Gift Management, Search, Filters & Admin Excel Export | Authenticated (`ADMIN` / `OPERATOR`) |
| `/admin/gifts/:id` | Gift Details & Audit Timestamps | Authenticated (`ADMIN` / `OPERATOR`) |
| `/display` | Full-Screen Second Monitor Display | Public (read-only, zero admin controls) |

---

## REST API & WebSocket

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/health` | Public | Server health check |
| `POST` | `/api/auth/login` | Public | Sign in (returns JWT + user role) |
| `GET` | `/api/auth/me` | Authenticated | Current user profile & role |
| `POST` | `/api/wedding-gifts` | Authenticated | Register gift (idempotent via `clientRequestId` UUID) |
| `GET` | `/api/wedding-gifts` | Authenticated | Paginated list with search & filters |
| `GET` | `/api/wedding-gifts/{id}` | Authenticated | Gift details |
| `PUT` | `/api/wedding-gifts/{id}` | Authenticated | Update gift |
| `DELETE` | `/api/wedding-gifts/{id}` | Authenticated | Soft delete gift |
| `POST` | `/api/wedding-gifts/{id}/display` | Authenticated | Push specific record to `/display` |
| `GET` | `/api/wedding-gifts/locations` | Authenticated | Suggest previously saved guest locations |
| `GET` | `/api/wedding-gifts/latest` | Public | Current/latest active gift for Display Screen |
| `GET` | `/api/wedding-gifts/display-mode` | Public | Current display mode (`LATEST_GUEST` / `WELCOME`) |
| `PUT` | `/api/wedding-gifts/display-mode` | Authenticated | Toggle Welcome Guest vs Latest Guest mode |
| `GET` | `/api/wedding-gifts/dashboard` | Authenticated | Dashboard stats (monetary totals included for `ADMIN` only) |
| `GET` | `/api/wedding-gifts/export` | **`ADMIN` only** | Download filtered Excel `.xlsx` report |

- **WebSocket STOMP Endpoint:** `ws://<host>:8080/ws`
- **Topic:** `/topic/wedding-gifts/latest`
- **Events:** `WEDDING_GIFT_CREATED`, `WEDDING_GIFT_UPDATED`, `WEDDING_GIFT_DELETED`, `WEDDING_GIFT_DISPLAY_SELECTED`, `DISPLAY_MODE_CHANGED` (gift DB mutations published strictly `AFTER_COMMIT`).

---

## Database Backup & Restore

```bash
# Create timestamped SQL backup in ./backups/ (auto-reads .env)
./scripts/backup.sh

# Restore from a SQL backup file
./scripts/restore.sh backups/wedding-gifts-YYYYMMDD-HHMMSS.sql
```

---

## Wedding Day Pre-Flight Checklist

1. **Change default passwords & `JWT_SECRET`** in `.env` before the event (if the database already has seeded users, update passwords directly or start with a fresh database).
2. **Test completely offline**: Turn off internet/WAN on the router and run `./scripts/healthcheck.sh`.
3. **Second monitor setup**: Open `http://localhost:3000/display` (or `http://<LAN_IP>:3000/display`) on the second monitor and press `F11` (Windows/Linux) or `Ctrl+Cmd+F` (macOS) for full-screen mode.
4. **Disable display sleep / screen saver** on the main laptop and second monitor.
5. **Reception desk login**: Sign reception staff in with `operator` (so Total USD and Total KHR stay private on their screen); sign family/couple in with `admin` when checking financial totals or exporting Excel.
6. **Periodic backups**: Run `./scripts/backup.sh` every 1–2 hours and export the full Excel report as `admin` at the end of the wedding, copying both files to a USB flash drive.
