# Startup guide

Every command you need to set up, run, test and reset Rythm Airways.
For background on how the project works, see [README.md](README.md).

All commands are run from the **project folder** (the folder that contains `backend`, `frontend` and `scripts`)
unless a step says `cd` somewhere else.

---

## 1. Quick start

On macOS or Linux:

```bash
./scripts/setup.sh     # only the first time on a computer
./scripts/start.sh     # every time you want to use the app
```

Then open **http://localhost:5173**.

To stop, press **Ctrl+C** in the terminal running `start.sh`.

On Windows, use the [manual commands](#5-manual-commands-windows-or-step-by-step) instead.

---

## 2. What you need installed

| Tool | Version | Check it with |
|---|---|---|
| Java (JDK) | 21 or newer | `java -version` |
| Node.js | 20 or newer | `node -v` |
| PostgreSQL **or** Docker Desktop | PostgreSQL 15+ | `psql --version` or `docker --version` |

You do **not** need to install Gradle. The project includes `./gradlew`, which downloads it for you.

---

## 3. The scripts

| Command | What it does | When to use it |
|---|---|---|
| `./scripts/setup.sh` | Checks your tools, creates `backend/.env` with a random login secret, creates the `rythm` database, and runs `npm install` | Once, on a new computer. Safe to run again. |
| `./scripts/start.sh` | Starts the database if needed, then the backend, then the frontend. Shows the address and demo logins. | Every time you work on the app |
| `./scripts/stop.sh` | Stops the backend and frontend. The database keeps running. | If you closed the terminal without pressing Ctrl+C, or a port is "already in use" |
| `./scripts/reset-database.sh` | Deletes **all** data and makes an empty database. The next start loads fresh demo data. It asks you to type `yes` first. | When the demo data looks old, or you want to start over |

While the app is running, its output goes to `logs/backend.log` and `logs/frontend.log`.

To watch the backend log live:

```bash
tail -f logs/backend.log
```

---

## 4. First start: what to expect

- **The first backend start takes a few minutes.** Gradle downloads its libraries, the database tables are created, and demo data is loaded: 17 airports, flights for 60 days, 8 members and 32 bookings.
- **Later starts take about 10 seconds.**
- **The backend keeps the schedule up to date by itself.** Every night it adds flights so you can always book 45 days ahead.

---

## 5. Manual commands (Windows, or step by step)

These do the same as the scripts. You need **two terminals**: one for the backend, one for the frontend.

### One-time setup

**a) Create the database.** Choose one option.

With Docker:

```bash
docker compose up -d
```

With PostgreSQL installed. On Windows, add `-U postgres` after `psql`:

```bash
psql -d postgres -c "CREATE ROLE rythm WITH LOGIN PASSWORD 'rythm';"
psql -d postgres -c "CREATE DATABASE rythm OWNER rythm;"
```

**b) Create the backend settings file.**

```bash
cd backend
cp .env.example .env          # Windows: copy .env.example .env
```

Open `backend/.env` and change `JWT_SECRET` to any random text of 32+ characters.

**c) Install the frontend packages.**

```bash
cd frontend
npm install
```

### Every time

**Terminal 1: backend.**

```bash
cd backend
./gradlew bootRun             # Windows: gradlew.bat bootRun
```

Wait until you see `Started BackendApplication`.

**Terminal 2: frontend.**

```bash
cd frontend
npm run dev
```

Open http://localhost:5173.

To stop, press **Ctrl+C** in both terminals.

---

## 6. Addresses and logins

| What | Address |
|---|---|
| Web app | http://localhost:5173 |
| Backend API | http://localhost:8080/api |
| Database | `localhost:5432`, database `rythm`, user `rythm`, password `rythm` |

| Account | Email | Password |
|---|---|---|
| Customer (has bookings in every state) | `demo@rythmairways.com` | `Demo@1234` |
| Admin (operations console at `/admin`) | `admin@rythmairways.com` | `Admin@1234` |
| Six more customers | `rahul.verma@example.com`, `priya.nair@example.com`, ... | `Demo@1234` |

---

## 7. Payments: sandbox or Razorpay

Payments are set in `backend/.env`. Restart the backend after changing it.

**Sandbox.** This is the default. No account is needed and no real payment page opens.

```
PAYMENT_PROVIDER=sandbox
```

Test cards for the sandbox:
- `4111 1111 1111 1111` is approved.
- `4000 0000 0000 0002` is declined.
- Use any future expiry date and any CVV.

**Razorpay (test mode).** This opens the real Razorpay checkout. Get the keys from Razorpay Dashboard → Account & Settings → API Keys.

```
PAYMENT_PROVIDER=razorpay
RAZORPAY_KEY_ID=rzp_test_...
RAZORPAY_KEY_SECRET=...
```

Test card for Razorpay:
- Card number `5267 3181 8797 5449`
- Any future expiry date and any CVV
- OTP `1234`

Never commit `backend/.env`. It is already git-ignored.

---

## 8. Tests and checks

| Command | Run from | What it checks |
|---|---|---|
| `./gradlew test` | `backend` | 15 backend tests. They use an in-memory database, so PostgreSQL isn't needed. |
| `npm run typecheck` | `frontend` | TypeScript types |
| `npm run lint` | `frontend` | Code style problems |
| `npm run build` | `frontend` | Builds the production web app into `frontend/dist` |

---

## 9. Useful database commands

Open a SQL prompt:

```bash
psql -h localhost -U rythm -d rythm        # password: rythm
```

Or, with Docker:

```bash
docker exec -it rythm-postgres psql -U rythm -d rythm
```

Inside the prompt:

| Command | What it does |
|---|---|
| `\dt` | List the tables |
| `select pnr, status, base_fare_total + tax_total + seat_charge_total as total from bookings order by created_at desc limit 10;` | Show the latest bookings |
| `\q` | Quit |

Docker database commands:

| Command | What it does |
|---|---|
| `docker compose up -d` | Start the database |
| `docker compose down` | Stop it. Your data is kept. |
| `docker compose down -v` | Stop it and **delete all data** |

---

## 10. When something goes wrong

| Problem | Fix |
|---|---|
| `Port 8080 is already in use` or `Port 5173 is already in use` | Run `./scripts/stop.sh`, then start again |
| `PostgreSQL is not running` | macOS (Homebrew): `brew services start postgresql`. Docker: open Docker Desktop, then `docker compose up -d`. |
| `password authentication failed for user "rythm"` | Run `./scripts/setup.sh`, or check `DB_USERNAME` and `DB_PASSWORD` in `backend/.env` |
| The backend stops during start-up | Read the end of `logs/backend.log`. The real error is usually the first line starting with `Caused by:`. |
| Blank page, or `504 (Outdated Optimize Dep)` in the browser console | Stop the app, run `cd frontend && npm run dev -- --force`, then reload the page |
| `npm ERR! EACCES` | Run `sudo chown -R $(id -u):$(id -g) ~/.npm`, then run `npm install` again |
| Java version errors | Run `java -version`. It must say 21 or newer. |
| Razorpay card field clears itself | Turn off ad blockers or Brave Shields for `localhost` |

More fixes are in the [README troubleshooting section](README.md#troubleshooting).
