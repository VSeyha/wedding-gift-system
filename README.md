# Wedding Gift Management System
### ប្រព័ន្ធគ្រប់គ្រងចំណងដៃអាពាហ៍ពិពាហ៍

A local-network, offline-ready web application for recording wedding gifts (ចំណងដៃ) and immediately displaying the latest registered guest on a second monitor in real time via WebSocket.

---

## Architecture

- **Backend (`backend/`)**: Java 21, Spring Boot 3.4, Spring Web, Spring Data JPA, Spring Security (JWT), Spring WebSocket (STOMP), Flyway, PostgreSQL, Apache POI (`.xlsx` export).
- **Frontend (`frontend/`)**: Nuxt 3, Vue 3 Composition API, Vuetify 3, Pinia, Vee-Validate + Yup, `@stomp/stompjs`, TypeScript, and **locally bundled offline fonts** (`Noto Sans Khmer`, `Plus Jakarta Sans`, `Cormorant Garamond`, `@mdi/font`) so no internet connection is required on wedding day.
- **Database**: PostgreSQL (`wedding_gift_entries` & `operators` managed via Flyway migrations).

---

## Quick Start (Local Network / Offline Ready)

### 1. Start PostgreSQL

Using Docker Compose:
```bash
docker compose up -d
```
*(Or use a local PostgreSQL 14+ instance with database `wedding_gifts`, user `wedding_admin`, password `wedding_secret`, or override via `.env`.)*

### 2. Start the Spring Boot Backend

```bash
cd backend
mvn spring-boot:run
```
- Runs on `http://0.0.0.0:8080`
- Automatically applies Flyway migrations (`V1__create_wedding_gift_entries.sql`, `V2__create_operators_table.sql`)
- Seeds default operator account:
  - **Username:** `admin`
  - **Password:** `wedding2026` *(override via `OPERATOR_USERNAME` and `OPERATOR_PASSWORD`)*

### 3. Start the Nuxt 3 Frontend

```bash
cd frontend
npm install
npm run dev
```
- Runs on `http://0.0.0.0:3000`
- Automatically resolves the backend host from the browser hostname (works seamlessly on both `localhost` and local Wi-Fi LAN IP addresses like `http://192.168.1.50:3000`).

---

## Screens

| Route | Purpose | Access |
|---|---|---|
| `/login` | Operator Sign In | Public |
| `/admin` | Operator Desk (Dashboard + Gift Form + Latest Preview + Recent Gifts) | Authenticated Operator |
| `/admin/gifts` | Gift Management, Search, Filters & Excel Export | Authenticated Operator |
| `/admin/gifts/:id` | Gift Details & Audit Timestamps | Authenticated Operator |
| `/display` | Full-Screen Second Monitor Latest Guest Display | Public (read-only, zero admin controls) |

---

## REST API & WebSocket

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `POST` | `/api/auth/login` | Public | Operator sign-in (returns JWT) |
| `GET` | `/api/auth/me` | Operator | Current operator profile |
| `POST` | `/api/wedding-gifts` | Operator | Register gift (idempotent via `clientRequestId` UUID) |
| `GET` | `/api/wedding-gifts` | Operator | Paginated list with search & filters |
| `GET` | `/api/wedding-gifts/{id}` | Operator | Gift details |
| `PUT` | `/api/wedding-gifts/{id}` | Operator | Update gift |
| `DELETE` | `/api/wedding-gifts/{id}` | Operator | Soft delete gift |
| `GET` | `/api/wedding-gifts/latest` | Public | Latest active gift for Display Screen |
| `GET` | `/api/wedding-gifts/dashboard` | Operator | Financial & count statistics (USD & KHR separate) |
| `GET` | `/api/wedding-gifts/export` | Operator | Download Excel `.xlsx` report |

- **WebSocket STOMP Endpoint:** `ws://<host>:8080/ws`
- **Topic:** `/topic/wedding-gifts/latest`
- **Events:** `WEDDING_GIFT_CREATED`, `WEDDING_GIFT_UPDATED`, `WEDDING_GIFT_DELETED` (published strictly `AFTER_COMMIT`).

---

## Database Backup & Restore

```bash
chmod +x scripts/backup.sh scripts/restore.sh

# Create timestamped SQL backup in ./backups/
./scripts/backup.sh

# Restore from a SQL backup file
./scripts/restore.sh backups/wedding-gifts-YYYYMMDD-HHMMSS.sql
```

On wedding day, run `./scripts/backup.sh` periodically and export the full Excel report from `/admin/gifts`, copying both files to an external USB drive.
