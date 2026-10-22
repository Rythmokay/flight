# Deploying for free

The app is hosted on three free services:

| Part | Service | Address after deploying |
|---|---|---|
| Database | **Neon** (PostgreSQL) | already set up |
| Backend (Spring Boot) | **Render** | `https://rythm-backend-ewn5.onrender.com` |
| Frontend (React) | **Vercel** | `https://<your-project>.vercel.app` |

Things to know about free plans:
- **The backend stays awake by itself.** Render's free plan puts an app to sleep after 15 minutes without visitors. To prevent that, the backend calls its own health route (`/api/health`) every 5 minutes. This turns on automatically on Render, which provides the app's address as `RENDER_EXTERNAL_URL`.
- **One always-on app uses about 744 of Render's 750 free hours a month.** Don't run a second free Render service in the same workspace, or both are stopped near the end of the month.
- **The Neon database still sleeps when it isn't used.** The backend closes idle database connections after 1 minute (`DB_MIN_IDLE=0`) and cleans up unpaid bookings only every 30 minutes (`HOLD_EXPIRY_CHECK=PT30M`). Without this, Neon would never sleep and would use up its 100 free compute hours a month.
- **The Neon database already has its tables and demo data.** The backend creates them automatically on an empty database. Neon's free plan has 1 GB of storage, and the app uses about 30 MB.

Never put passwords or keys in files that are committed. They go only in the Render and Vercel dashboards.

---

## Step 1: Database (Neon)

The database is already created and filled. You only need its connection details for step 2.

In the Neon dashboard, open your project and click **Connect**. Note these values:

| Render setting | Value |
|---|---|
| `DB_URL` | `jdbc:postgresql://<host>/neondb?sslmode=require&reWriteBatchedInserts=true` |
| `DB_USERNAME` | `neondb_owner` |
| `DB_PASSWORD` | your Neon password |

For `<host>`, use the address **without** `-pooler`, for example `ep-xxxx.ap-southeast-1.aws.neon.tech`. The backend keeps its own connection pool, and the startup database migrations need a direct connection.

Note the URL starts with `jdbc:postgresql://`, **not** `postgresql://`, and the user and password are **not** in it.

---

## Step 2: Backend (Render)

1. Sign in at https://render.com with GitHub.
2. Click **New +** → **Blueprint**, then pick the `flight` repository.
3. Render reads `render.yaml` and asks for these values:
   - `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`: from step 1.
   - `CORS_ORIGINS`: type `http://localhost:5173` for now. You change it in step 4.
   - `RAZORPAY_KEY_ID` and `RAZORPAY_KEY_SECRET`: leave them empty to use the sandbox payment gateway.
4. Click **Apply**. The first build takes about 5–10 minutes.
5. When the status is **Live**, open `https://<your-service>.onrender.com/api/health`. It should show `{"status":"UP",...}`.
6. In the Render logs you should see `Keep-alive is on: calling https://... every 5 minutes`.

If the name `rythm-backend` was already taken, Render gives the service a different address. Use your real address in the next steps.

---

## Step 3: Frontend (Vercel)

1. Sign in at https://vercel.com with GitHub.
2. Click **Add New…** → **Project**, then import the `flight` repository.
3. Set **Root Directory** to `frontend`. Vercel detects Vite and fills in the build settings itself.
4. Open **Environment Variables** and add:

   | Name | Value |
   |---|---|
   | `VITE_API_URL` | `https://rythm-backend-ewn5.onrender.com/api` |

5. Click **Deploy**. Note your address, for example `https://rythm-flight.vercel.app`.

---

## Step 4: Connect the two

1. In Render, open `rythm-backend`, then **Environment**.
2. Set `CORS_ORIGINS` to your Vercel address, for example `https://rythm-flight.vercel.app`.
   - Don't put a `/` at the end.
   - Separate several addresses with commas.
3. Save. Render restarts the backend.

Open your Vercel address and sign in with `demo@rythmairways.com` / `Demo@1234`.

---

## Optional: Razorpay payments

1. In Render, open **Environment** and set these three values:
   - `PAYMENT_PROVIDER` = `razorpay`
   - `RAZORPAY_KEY_ID` = your key id
   - `RAZORPAY_KEY_SECRET` = your key secret
2. Use **test mode** keys from the Razorpay dashboard.
3. Create new keys rather than reusing any that were ever shared in chat or email.

---

## Updating the live app

Push to the `main` branch on GitHub. Render and Vercel then build and deploy the new version automatically.

---

## Problems

| Problem | Fix |
|---|---|
| The site loads but nothing appears, or you get "Network Error" | The backend is asleep: wait a minute and reload. If it still fails, check that `CORS_ORIGINS` in Render exactly matches your Vercel address. |
| Render log shows `password authentication failed` | Check `DB_USERNAME` and `DB_PASSWORD` |
| Render log shows `The connection attempt failed` | Check `DB_URL`. It must start with `jdbc:postgresql://` and end with `?sslmode=require...` |
| Page not found (404) when reloading a page like `/trips` | `frontend/vercel.json` is missing, or the Vercel Root Directory is not set to `frontend` |
| You want to start the database over | In Neon, go to **Branches** → **Reset from parent**, or delete and recreate the database. The next backend start fills it again. |

---

## Running the Docker image on your own computer

```bash
docker build -t rythm-backend backend
docker run -p 8080:8080 --env-file backend/.env rythm-backend
```

When the backend runs in Docker, `localhost` means the container itself, not your computer. So if `backend/.env` points at a database on your own computer, change its host from `localhost` to `host.docker.internal`.
