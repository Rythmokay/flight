# Rythm Airways: Flight Reservation System

A full-stack airline booking application:

- **Backend:** Spring Boot 4 (Java 21) REST API, Spring Data JPA / Hibernate, **PostgreSQL**, Flyway migrations
- **Frontend:** React 19 + TypeScript + Vite
- **Payments:** Razorpay Checkout, or a built-in sandbox gateway that needs no account

Customers can search flights, pick fares and seats, pay, manage bookings, check in online and download boarding passes. Staff get an operations console.

> **Just want to run it?** See **[STARTUP.md](STARTUP.md)**: `./scripts/setup.sh` once, then `./scripts/start.sh`.
> **Putting it online for free?** See **[DEPLOY.md](DEPLOY.md)** (Render + Neon + Vercel).

---

## Contents

1. [Features](#features)
2. [Requirements](#requirements)
3. [Setup on a new computer](#setup-on-a-new-computer)
4. [Demo accounts and test payments](#demo-accounts-and-test-payments)
5. [Configuration](#configuration)
6. [Environment values](#environment-values)
7. [Database](#database)
8. [Project structure](#project-structure)
9. [Tests](#tests)
10. [Troubleshooting](#troubleshooting)
11. [API reference](#api-reference)

---

## Features

| Area | What it does |
|---|---|
| Search | One-way and return trips between 17 airports. Adults, children and infants. Economy and Business. Cheapest-fare date strip, departure-time filters and sorting. |
| Fares | Saver, Classic, Flex, Business Classic and Business Flex. Each fare has a booking class, baggage allowance, change and cancellation fees, seat entitlement and miles earned. Prices include GST and airport fees. |
| Booking | Creates a 6-character booking reference (PNR) and holds the seats for 20 minutes. Passenger rules are enforced: age bands, one infant per adult, titles, and passports for international trips. Meal and assistance requests are supported. |
| Seats | Real seat maps for four aircraft types. Standard, preferred, extra-legroom and exit-row seats, priced by fare. |
| Payment | Razorpay Checkout (cards, net banking, wallets), or the sandbox gateway. Paying issues 13-digit e-tickets and credits loyalty miles. |
| Manage booking | Guests use reference + last name; members use their account. Change seats, cancel with an instant refund quote, print the itinerary. |
| Check-in | Opens 48 hours and closes 60 minutes before departure. Dangerous goods declaration. Boarding passes with a scannable code. |
| Flight status | Look up by flight number or route; shows delays and cancellations. |
| Accounts | Rythm Miles sign-up and sign-in, tiers (Blue to Platinum), profile and password. |
| Operations | Admin console: sales figures, daily departures with load factor, delay/cancel/gate updates, reservation search. |

---

## Requirements

Install these on the new computer:

| Tool | Version | Check with | Download |
|---|---|---|---|
| Java (JDK) | **21** | `java -version` | [Adoptium Temurin 21](https://adoptium.net/) |
| Node.js | **20 or newer** | `node -v` | [nodejs.org](https://nodejs.org/) |
| PostgreSQL | **15 or newer** | `psql --version` | [postgresql.org](https://www.postgresql.org/download/) |
| *or* Docker Desktop | any recent | `docker --version` | [docker.com](https://www.docker.com/products/docker-desktop/) |

You need **either** PostgreSQL **or** Docker; Docker can run PostgreSQL for you.

You don't need to install Gradle. The project includes a Gradle wrapper (`./gradlew`) that downloads the right version itself.

---

## Setup on a new computer

### 1. Get the code

```bash
git clone <your-repository-url> flight
cd flight
```

(or unzip the project folder and `cd` into it)

### 2. Start PostgreSQL

Pick **one** option.

**Option A: Docker (easiest)**

```bash
docker compose up -d
```

This starts PostgreSQL 17 with database `rythm`, user `rythm` and password `rythm` on port 5432. Your data survives restarts.

**Option B: PostgreSQL installed on your computer**

Create the database and user once:

```bash
psql -d postgres -c "CREATE ROLE rythm WITH LOGIN PASSWORD 'rythm';"
psql -d postgres -c "CREATE DATABASE rythm OWNER rythm;"
```

On Windows, or if `psql -d postgres` asks for a password, run it as the `postgres` superuser: `psql -U postgres -d postgres -c "..."`.

You don't create any tables yourself. The backend creates them automatically (see [Database](#database)).

### 3. Configure the backend

```bash
cd backend
cp .env.example .env        # Windows: copy .env.example .env
```

The defaults in `.env` match the database from step 2, so it works as-is. Edit it if your database settings differ, or to enable Razorpay (see [Configuration](#configuration)).

### 4. Start the backend (API)

```bash
cd backend
./gradlew bootRun           # Windows: gradlew.bat bootRun
```

The first start takes a minute or two: Gradle downloads its dependencies, the tables are created, and about 125,000 rows of demo data are loaded. It's ready when the log shows:

```
Loaded demo data: 32 bookings for 8 members
```

The API is now running at **http://localhost:8080**.

### 5. Start the frontend (web app)

Open a **second** terminal:

```bash
cd frontend
npm install
npm run dev
```

Open **http://localhost:5173** in your browser. The web app sends `/api` requests to the backend on port 8080.

### Next time

Steps 1–3 are only needed once. After that:

```bash
docker compose up -d                 # only if you use Docker for PostgreSQL
cd backend  && ./gradlew bootRun     # terminal 1
cd frontend && npm run dev           # terminal 2
```

---

## Demo accounts and test payments

All demo accounts are created automatically.

| Role | Email | Password | What to try |
|---|---|---|---|
| Member (Gold) | `demo@rythmairways.com` | `Demo@1234` | **My trips:** a booking departing tomorrow ready for check-in, one already checked in, a family Business trip to London, and past, cancelled and unpaid bookings |
| Members | `rahul.verma@example.com`, `priya.nair@example.com`, `arjun.mehta@example.com`, `sara.thomas@example.com`, `kabir.singh@example.com`, `meera.iyer@example.com` | `Demo@1234` | More bookings in every state |
| Operations (admin) | `admin@rythmairways.com` | `Admin@1234` | Operations console (menu under your name → Operations console) |

Members can also sign in with their Rythm Miles number, e.g. `AX100200300`.

**Test payments**

| Gateway | How to pay |
|---|---|
| Sandbox (default) | Card `4111 1111 1111 1111`, any future expiry, any CVV. Cards ending `0002` are declined. |
| Razorpay test mode | Card `5267 3181 8797 5449`, any future expiry, any CVV, any OTP (e.g. `1234`). Or choose **Netbanking**, pick a bank and click **Success**. No real money is charged. |

---

## Configuration

All settings are read from `backend/.env`. Copy `backend/.env.example` to create it.

| Setting | Default | Meaning |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/rythm?reWriteBatchedInserts=true` | PostgreSQL address. Change the port if your database isn't on 5432. |
| `DB_USERNAME` / `DB_PASSWORD` | `rythm` / `rythm` | Database login |
| `JWT_SECRET` | a development value | Secret for signing login tokens. **Set your own random value (32+ characters) for anything public.** |
| `CORS_ORIGINS` | `http://localhost:5173` | Web app address allowed to call the API |
| `PAYMENT_PROVIDER` | `sandbox` | `sandbox` or `razorpay` |
| `RAZORPAY_KEY_ID` / `RAZORPAY_KEY_SECRET` | empty | Razorpay API keys, needed when `PAYMENT_PROVIDER=razorpay` |

Other settings (seat hold time, check-in window, schedule length, airline code) are under `app:` in `backend/src/main/resources/application.yml`.

### Enabling Razorpay

1. Sign up at [dashboard.razorpay.com](https://dashboard.razorpay.com). Test mode needs no KYC.
2. Switch to **Test Mode**, then go to **Account & Settings → API Keys → Generate Key**.
3. Put the keys in `backend/.env`:
   ```properties
   PAYMENT_PROVIDER=razorpay
   RAZORPAY_KEY_ID=rzp_test_xxxxxxxx
   RAZORPAY_KEY_SECRET=xxxxxxxxxxxxxxxx
   ```
4. Restart the backend.

How it works:
1. The backend creates a Razorpay order for the booking total.
2. The customer pays in Razorpay's window. Card details never reach this server.
3. The backend verifies Razorpay's signature and confirms the payment with Razorpay's API before issuing tickets.
4. Cancellations are refunded through Razorpay automatically.

**Never commit `backend/.env`.** It's already listed in `.gitignore`.

---

## Environment values

Every setting the app uses, where it's set, and its value.

Passwords and secret keys are **not** written here. Each row instead says where to find the value. Anything committed stays in the git history for good, and this repository has been public before.

### Local development: `backend/.env`

```properties
DB_URL=jdbc:postgresql://localhost:5432/rythm?reWriteBatchedInserts=true
DB_USERNAME=rythm
DB_PASSWORD=rythm
JWT_SECRET=<any random text, 32+ characters: run  openssl rand -hex 32>
CORS_ORIGINS=http://localhost:5173
PAYMENT_PROVIDER=razorpay
RAZORPAY_KEY_ID=rzp_test_TqSopAgTIA70x2
RAZORPAY_KEY_SECRET=<Razorpay dashboard → Account & Settings → API Keys>
```

`./scripts/setup.sh` writes this file for you, with a random `JWT_SECRET`. It uses `PAYMENT_PROVIDER=sandbox`, which needs no Razorpay keys.

### Production backend: Render → `rythm-backend` → Environment

| Variable | Value |
|---|---|
| `DB_URL` | `jdbc:postgresql://ep-shy-silence-a1sdcyo1.ap-southeast-1.aws.neon.tech/neondb?sslmode=require&reWriteBatchedInserts=true` |
| `DB_USERNAME` | `neondb_owner` |
| `DB_PASSWORD` | Neon dashboard → **Roles** → `neondb_owner` (or **Connect** → show password) |
| `DB_POOL_SIZE` | `5` |
| `DB_MIN_IDLE` | `0` (close unused database connections so Neon can sleep) |
| `DB_IDLE_TIMEOUT_MS` | `60000` (after 1 minute) |
| `HOLD_EXPIRY_CHECK` | `PT30M` (clean up unpaid bookings every 30 minutes) |
| `KEEP_ALIVE_URL` | Not needed: Render sets `RENDER_EXTERNAL_URL`, and the backend pings `/api/health` on it every 5 minutes |
| `JWT_SECRET` | Generated by Render. Leave it as is. |
| `CORS_ORIGINS` | `https://rythm-flight.vercel.app` |
| `PAYMENT_PROVIDER` | `sandbox`, or `razorpay` to take payments through Razorpay |
| `RAZORPAY_KEY_ID` | `rzp_test_TqSopAgTIA70x2` (test mode) |
| `RAZORPAY_KEY_SECRET` | Razorpay dashboard → Account & Settings → API Keys |

### Production frontend: Vercel → `rythm-flight` → Settings → Environment Variables

| Variable | Value |
|---|---|
| `VITE_API_URL` | `https://rythm-backend-ewn5.onrender.com/api` |

### Neon database

| What | Value |
|---|---|
| Dashboard | https://console.neon.tech (region `ap-southeast-1`, Singapore) |
| Database / user | `neondb` / `neondb_owner` |
| Direct host (use for the backend) | `ep-shy-silence-a1sdcyo1.ap-southeast-1.aws.neon.tech` |
| Pooled host (for short-lived tools) | `ep-shy-silence-a1sdcyo1-pooler.ap-southeast-1.aws.neon.tech` |

To open a SQL prompt on the production database, run this. It asks for the Neon password:

```bash
psql "postgresql://neondb_owner@ep-shy-silence-a1sdcyo1.ap-southeast-1.aws.neon.tech/neondb?sslmode=require"
```

### Hosted addresses

| What | Address |
|---|---|
| Website | https://rythm-flight.vercel.app |
| Backend API | https://rythm-backend-ewn5.onrender.com/api |
| Vercel | account `rythmjagga1609`, project `rythm-flight` |
| GitHub | https://github.com/Rythmokay/flight (private) |

---

## Database

### Overview

| | |
|---|---|
| Database | PostgreSQL (database `rythm`) |
| ORM | Spring Data JPA with Hibernate. Entities are the Java classes annotated with `@Entity`. |
| Schema | Created and versioned by **Flyway** from SQL files in `backend/src/main/resources/db/migration/` |
| Validation | On start-up Hibernate checks every entity against the real tables (`ddl-auto: validate`) and refuses to start if they differ. Hibernate never changes the schema itself. |
| Demo data | Inserted by Java seeders (`backend/src/main/java/org/flight/backend/seed/`) on first start, with dates relative to today |

### Tables

| Table | Holds |
|---|---|
| `airports` | IATA/ICAO codes, city, country, time zone |
| `flights` | One row per flight per day: times, aircraft, terminals, gate, status |
| `flight_fares` | The five fares of each flight: price and seats left |
| `users` | Members: name, email, BCrypt password hash, Rythm Miles number, tier, miles |
| `bookings` | One row per booking reference (PNR): status, contact, totals |
| `booking_segments` | The flights in a booking, with the fare chosen |
| `passengers` | Names, date of birth, passport, meal and assistance requests, e-ticket number |
| `ticket_coupons` | One passenger on one flight: seat, price paid, check-in state |
| `payments` | Payments and refunds (provider, method, Razorpay ids) |
| `flyway_schema_history` | Created by Flyway; records which migrations have run |

The full definition, with all constraints and indexes, is in `backend/src/main/resources/db/migration/V1__create_schema.sql`.

### Changing the schema

1. Change the entity class, e.g. add a field.
2. Add a **new** migration file with the next version number, e.g. `V2__add_passenger_email.sql`:
   ```sql
   ALTER TABLE passengers ADD COLUMN email VARCHAR(120);
   ```
3. Restart the backend. Flyway applies the new file once and records it.

**Never edit a migration that has already run.** Flyway checks every file it has run before and will refuse to start if one changed.

### Looking at the data

```bash
psql -h localhost -U rythm -d rythm          # password: rythm
# with Docker: docker exec -it rythm-postgres psql -U rythm -d rythm
```

```sql
\dt                                             -- list tables
SELECT pnr, status, created_at FROM bookings ORDER BY created_at DESC LIMIT 10;
```

You can also use any database tool (pgAdmin, DBeaver, IntelliJ). Connect with host `localhost`, port `5432`, database `rythm`, user `rythm`, password `rythm`.

### Starting over with fresh demo data

```bash
# Docker
docker compose down -v && docker compose up -d

# Installed PostgreSQL
psql -d postgres -c "DROP DATABASE rythm;" -c "CREATE DATABASE rythm OWNER rythm;"
```

Then restart the backend; it rebuilds the tables and reloads the demo data.

---

## Project structure

The backend follows the classic **MVC** (Model–View–Controller) layout. The **View** is the React
web app in `frontend/`, which talks to the backend's controllers over HTTP.

```
flight/
├── docker-compose.yml          PostgreSQL for local development
├── README.md
├── backend/                    Spring Boot API (Gradle)
│   ├── .env.example            Settings template (copy to .env)
│   └── src/main/
│       ├── resources/
│       │   ├── application.yml
│       │   └── db/migration/   Flyway SQL migrations (the database schema)
│       └── java/org/flight/backend/
│           ├── controller/     Receives HTTP requests and returns responses (no business logic)
│           ├── service/        Business rules: pricing, booking, seats, check-in, payments
│           ├── repository/     Database access (Spring Data JPA)
│           ├── model/          Entities, one class per database table
│           │   └── enums/      Fixed lists of values (booking status, cabin class, ...)
│           ├── dto/
│           │   ├── request/    Data the app receives (forms, search filters)
│           │   └── response/   Data the app sends back as JSON
│           ├── config/         Security, login tokens, typed settings
│           ├── exception/      Error types and the global error handler
│           ├── client/         Calls to outside services (Razorpay) and the sandbox payment gateway
│           ├── seed/           Demo data: airports, route network, schedule, bookings
│           └── util/           Small helpers (booking references, money rounding, boarding pass barcode)
└── frontend/                   React + TypeScript web app (Vite)
    └── src/
        ├── pages/              One component per screen
        ├── components/         Reusable pieces: ui/, layout/, search/, flights/, booking/, checkin/, account/, admin/
        ├── api/                Functions that call the backend
        ├── types/              TypeScript types for every API response
        ├── context/            Sign-in state and booking-flow state
        ├── hooks/              Reusable React hooks
        ├── utils/              Formatting, validation, constants
        └── styles/             Design tokens (colours, spacing) and base styles
```

### How a request flows through the backend

Taking "show my booking" as an example:

1. `controller/BookingController` receives `GET /api/bookings/{pnr}`.
2. It calls `service/ManageBookingService`. The service checks who may see the booking and loads it through `repository/BookingRepository`.
3. The repository returns `model/Booking` entities. Hibernate builds the SQL.
4. `service/BookingMapper` turns the entities into a `dto/response/BookingResponse`.
5. The controller returns it, and Spring sends it to the browser as JSON.

Rules of thumb:
- Controllers stay thin.
- Business rules live in services.
- Only repositories talk to the database.
- Entities never leave the backend; DTOs do.

## Tests

```bash
cd backend
./gradlew test                       # unit tests + a search → book → pay → cancel test

cd frontend
npm run typecheck                    # TypeScript type check
npm run build                        # type check + production build
npm run lint
```

The backend tests use an in-memory H2 database, so they run without PostgreSQL.

---

## Troubleshooting

| Problem | Fix |
|---|---|
| `Connection to localhost:5432 refused` | PostgreSQL isn't running. Run `docker compose up -d`, or start your installed PostgreSQL. |
| `password authentication failed for user "rythm"` | The user doesn't exist or has a different password. Repeat setup step 2, or fix `DB_USERNAME`/`DB_PASSWORD` in `backend/.env`. |
| `database "rythm" does not exist` | Create it (setup step 2). |
| Port 5432 already used when starting Docker | Another PostgreSQL is running. Start Docker on another port with `POSTGRES_PORT=5433 docker compose up -d`, then set `DB_URL=jdbc:postgresql://localhost:5433/rythm?reWriteBatchedInserts=true` in `backend/.env`. |
| `Port 8080 was already in use` | Another program uses port 8080. Stop it, or add `SERVER_PORT=8081` to `backend/.env` and start the frontend with `API_PROXY_TARGET=http://localhost:8081 npm run dev`. |
| `Schema-validation: missing column ...` | An entity was changed without a migration. Add a new `V…__.sql` migration (see [Changing the schema](#changing-the-schema)). |
| `Migration checksum mismatch` | A migration file that already ran was edited. Undo the edit and put the change in a new migration, or reset the database. |
| `Unsupported class file major version` / Gradle toolchain errors | Java 21 isn't the active JDK. Check `java -version`. |
| Blank page or `504 (Outdated Optimize Dep)` in the browser console | Vite's cache is stale (usually after reinstalling packages). Stop `npm run dev`, then run `npm run dev -- --force`. |
| `npm ERR! EACCES` / permission errors | Your npm cache has files owned by root. Fix it with `sudo chown -R $(id -u):$(id -g) ~/.npm`, then run `npm install` again. |
| Razorpay card field clears or shows "invalid card number" | Use test card `5267 3181 8797 5449`. Turn off browser shields or ad blockers (e.g. Brave Shields) for `localhost`. |

---

## API reference

```
POST /api/auth/register | /api/auth/login        GET|PUT /api/users/me    PUT /api/users/me/password
GET  /api/airports?q=     GET /api/airports/{code}/destinations
GET  /api/flights/search | /api/flights/low-fares | /api/flights/status
POST /api/bookings        GET /api/bookings       GET /api/bookings/{pnr}?lastName=
GET  /api/bookings/{pnr}/segments/{id}/seat-map   PUT /api/bookings/{pnr}/seats
GET  /api/payments/config   GET /api/health   (no login; never touches the database)
POST /api/bookings/{pnr}/payment/razorpay-order   POST /api/bookings/{pnr}/payment/razorpay-verify
POST /api/bookings/{pnr}/payment                  (sandbox gateway only)
GET  /api/bookings/{pnr}/cancellation-quote       POST /api/bookings/{pnr}/cancel
POST /api/check-in/retrieve   POST /api/check-in/{pnr}/segments/{id}   GET /api/check-in/{pnr}/boarding-passes
GET  /api/admin/dashboard | /api/admin/flights?date= | /api/admin/bookings?status=&q=   PATCH /api/admin/flights/{id}
```

Guests access a booking by adding `?lastName=` (a passenger's last name); signed-in members send their login token instead.
