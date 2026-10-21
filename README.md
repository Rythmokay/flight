# Altair Airways: Flight Reservation System

A full-stack airline booking application: **Spring Boot 4 (Java 21)** REST API and a **React 19 + Vite** web client.

## Features

| Area | What it does |
|---|---|
| Search | One-way and return search by city, airport or IATA code. Adult, child and infant passengers. Economy and Business cabins. ±3-day low-fare ribbon, departure-time filters, sorting. |
| Fares | Branded fare families (Saver / Classic / Flex / Business Classic / Business Flex). Each has a booking class (RBD), baggage allowance, change and cancellation fees, seat entitlement and miles earn rate. Prices show base fare plus GST, UDF and ASF. |
| Booking | Creates a PNR (6-character record locator) with a 20-minute seat hold. Validates passengers against IATA-style rules: ADT/CHD/INF age bands, one infant per adult, MR/MRS/MS/DR vs MSTR/MISS titles. On international routes, passport details are required and must be valid 6 months beyond travel. Meal and assistance SSRs (AVML, VGML, WCHR…). |
| Seats | Aircraft-specific seat maps (A320neo, A321neo, 737 MAX 8, 787-9) with standard, preferred, extra-legroom and exit-row seats. Fare-based seat pricing. Exit-row eligibility rules. |
| Payment | Card (Luhn, brand, expiry and CVV checks), UPI and net banking through a pluggable `PaymentGateway`. Successful payment issues 13-digit e-tickets and credits Altair Miles. |
| Manage booking | Guest access by PNR + last name, or via the account. Seat changes, cancellation with a refund quote, printable itinerary. |
| Check-in | Online check-in opens 48 h and closes 60 min before departure. Includes a dangerous goods declaration and free seat auto-assignment. Boarding passes carry boarding group, sequence number and an IATA BCBP QR code. |
| Flight status | Look up by flight number or route. Live status (on time, delayed, boarding, departed, landed). |
| Accounts | Altair Miles signup/login by email or membership number, tiers (Blue → Platinum), profile and password management. JWT auth. |
| Operations | Admin console: KPIs, daily departures with load factor, delay/cancel/gate updates, reservation search. |

## Project structure

```
backend/                      Spring Boot API (Gradle)
  src/main/java/org/flight/backend/
    config/                   Security, JWT, typed app properties
    common/                   Errors, shared enums, utilities
    auth/  user/              Registration, login, profile
    airport/  flight/         Airports, schedule, search, pricing, status
    seat/                     Seat catalogue, occupancy, pricing, selection
    booking/                  PNR lifecycle, rules, cancellation, hold expiry
    payment/                  Payments, card validation, gateway abstraction
    checkin/                  Check-in window, boarding passes, BCBP encoding
    admin/                    Operations endpoints
    seed/                     Airports, route network, schedule generator
frontend/                     React client (Vite)
  src/
    api/                      Axios client + one module per resource
    context/                  Auth and booking-flow state
    hooks/  utils/            Reusable hooks, formatting, validation
    components/               ui/, layout/, search/, flights/, booking/, checkin/, account/, admin/
    pages/                    Route-level screens
    styles/                   Design tokens and base styles
```

## Running locally

Requirements: JDK 21 and Node 20+.

```bash
# 1. API on http://localhost:8080 (H2 file database in backend/data, seeded on first start)
cd backend
./gradlew bootRun

# 2. Web app on http://localhost:5173 (proxies /api to the backend;
#    set API_PROXY_TARGET if the API runs on another port)
cd frontend
npm install
npm run dev
```


### Demo data

A fresh database is seeded automatically on first start:

- **Airports and routes:** 17 airports. Every pair of Indian cities has daily non-stop flights, plus international service to Dubai, Doha, Singapore, Bangkok and London.
- **Schedule:** about 350 flights a day, from 14 days ago to 45 days ahead.
- **Members:** 8 accounts (all password `Demo@1234`).
- **Bookings:** 32 bookings covering every state: flown, upcoming, seats chosen, checked in, cancelled and refunded, awaiting payment, expired.
- **Disruptions:** some of today's flights are delayed and one is cancelled.

| Role | Email | Password | Try |
|---|---|---|---|
| Member (Gold) | demo@altairairways.com | Demo@1234 | My trips: a family trip in Business to London, a booking departing tomorrow that is ready for check-in, one already checked in, past and cancelled trips |
| Members | rahul.verma@ / priya.nair@ / arjun.mehta@ / sara.thomas@ / kabir.singh@ / meera.iyer@example.com | Demo@1234 | Assorted bookings |
| Operations (admin) | admin@altairairways.com | Admin@1234 | Operations console |

To start over with fresh data, stop the API and delete `backend/data/`.

### Payments

Payments go through **Razorpay Standard Checkout** when Razorpay keys are configured. Otherwise the app falls back to a built-in sandbox gateway.

How the Razorpay flow works:
1. The backend creates a Razorpay order for the booking total.
2. The customer pays in Razorpay's checkout window. Card and bank details never reach this server.
3. The backend verifies the HMAC signature, confirms the payment with Razorpay's API and then issues e-tickets.
4. Cancellations refund through Razorpay's refund API.

To enable it, create `backend/.env`. This file is git-ignored, so the secret stays out of version control:

```properties
PAYMENT_PROVIDER=razorpay
RAZORPAY_KEY_ID=rzp_test_xxxxxxxx
RAZORPAY_KEY_SECRET=xxxxxxxxxxxxxxxx
```

Get test keys from the Razorpay Dashboard under **Test Mode → Account & Settings → API Keys**. In test mode, pick Netbanking and any bank, then click **Success** on Razorpay's test bank page.

Without `backend/.env`, the sandbox gateway is used:
- `4111 1111 1111 1111` is approved.
- Cards ending `0002` or `9995` are declined.
- UPI ID `failure@upi` fails.

### Configuration

All settings are in `backend/src/main/resources/application.yml`:
- `app.booking.hold-minutes`
- `app.check-in.*`
- `app.schedule.days-ahead`
- airline designator and ticket prefix

For production, set `JWT_SECRET` and `CORS_ORIGINS`. To use MySQL instead of H2, run with `SPRING_PROFILES_ACTIVE=mysql` and set `DB_URL`, `DB_USERNAME` and `DB_PASSWORD`.

## Tests

```bash
cd backend && ./gradlew test     # unit tests + search → book → pay → cancel integration test
cd frontend && npm run build && npm run lint
```

## Main API endpoints

```
POST /api/auth/register | /api/auth/login        GET|PUT /api/users/me
GET  /api/airports?q=                            GET /api/flights/search | /low-fares | /status
POST /api/bookings          GET /api/bookings    GET /api/bookings/{pnr}?lastName=
GET  /api/bookings/{pnr}/segments/{id}/seat-map  PUT /api/bookings/{pnr}/seats
POST /api/bookings/{pnr}/payment/razorpay-order  POST /api/bookings/{pnr}/payment/razorpay-verify
POST /api/bookings/{pnr}/payment (sandbox only)  GET /api/bookings/{pnr}/cancellation-quote
GET  /api/payments/config
POST /api/bookings/{pnr}/cancel
POST /api/check-in/retrieve   POST /api/check-in/{pnr}/segments/{id}   GET /api/check-in/{pnr}/boarding-passes
GET  /api/admin/dashboard | /api/admin/flights?date= | /api/admin/bookings   PATCH /api/admin/flights/{id}
```
