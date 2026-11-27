# CardHub — Card Servicing Platform

A small full-stack card servicing app I built to practice the patterns I use at work:
a Spring Boot REST API backed by JPA/PostgreSQL, and a React + TypeScript front end
that consumes it. You can view your cards, drill into transactions, see a monthly
spending summary, and make a payment that updates the balance in real time.

> Demo project with seeded sample data — not a real financial service. Only the last
> four digits of card numbers are ever stored.

## Architecture

```mermaid
flowchart LR
    Browser["React + TypeScript<br/>(Vite, port 5173)"]
    API["Spring Boot 3 API<br/>(port 8080)"]
    DB[("PostgreSQL 16<br/>(prod profile)")]
    H2[("H2 in-memory<br/>(default profile)")]

    Browser -->|"/api (proxied)"| API
    API --> DB
    API -.-> H2
```

The backend follows a standard layered structure — controllers handle HTTP, services
hold the business rules, repositories are Spring Data JPA. A payment is a single
database transaction: it records the payment, lowers the card balance, and writes a
matching credit transaction so the payment appears in the activity feed. If any step
fails, everything rolls back.

## Tech stack

| Layer    | Technology                                                              |
| -------- | ----------------------------------------------------------------------- |
| Backend  | Java 17, Spring Boot 3.3, Spring Data JPA / Hibernate, Spring Security  |
| Database | PostgreSQL 16 (prod), H2 in-memory (default/demo)                        |
| Frontend | React 18, TypeScript, Vite, React Router, Axios                          |
| Testing  | JUnit 5, Mockito, AssertJ, MockMvc                                       |
| DevOps   | Docker, Docker Compose, GitHub Actions CI                                |

## Features

- **Dashboard** — all cards with balance, available credit, and limit usage at a glance
- **Card details** — full transaction history plus a monthly summary (spent, paid, and spending by category)
- **Payments** — submit a payment from a bank account or debit card; the balance and activity feed update immediately
- **Validation & clean errors** — Bean Validation on requests, RFC 7807 `ProblemDetail` responses for errors
- **Seeded demo data** — three cards with realistic transactions, created on startup (default profile only)

## Running it

### Option 1: Docker Compose (everything)

```bash
docker compose up --build
```

- Front end: http://localhost:5173
- API: http://localhost:8080/api/cards
- PostgreSQL on port 5432 (data persists in a Docker volume)

### Option 2: Local development

Backend (uses the in-memory H2 database with seeded data — nothing to install):

```bash
cd backend
mvn spring-boot:run
```

Front end, in a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Then open http://localhost:5173. The Vite dev server proxies `/api` calls to the
backend on port 8080.

To run the backend against PostgreSQL instead, start it with the `prod` profile and
database environment variables:

```bash
SPRING_PROFILES_ACTIVE=prod DB_URL=jdbc:postgresql://localhost:5432/cardhub \
DB_USERNAME=cardhub DB_PASSWORD=cardhub mvn spring-boot:run
```

### Tests

```bash
cd backend && mvn test     # unit tests (Mockito) + MockMvc controller tests
cd frontend && npm run build   # type-check + production build
```

## API endpoints

| Method | Endpoint                      | Description                                  |
| ------ | ----------------------------- | -------------------------------------------- |
| GET    | `/api/cards`                  | List all cards                               |
| GET    | `/api/cards/{id}`             | Get one card                                 |
| GET    | `/api/cards/{id}/transactions`| Transaction history, newest first            |
| GET    | `/api/cards/{id}/summary`     | Monthly totals and spending by category      |
| POST   | `/api/payments`               | Make a payment `{ cardId, amount, method }`  |

Example payment:

```bash
curl -X POST http://localhost:8080/api/payments \
  -H 'Content-Type: application/json' \
  -d '{"cardId": 1, "amount": 250.00, "method": "BANK_ACCOUNT"}'
```

## Screenshots

_Screenshots to be added — run the app with Docker Compose and capture the dashboard
and card details pages here._

## Project structure

```
cardhub/
├── backend/                 # Spring Boot API
│   └── src/main/java/com/gopivaka/cardhub/
│       ├── controller/      # REST endpoints
│       ├── service/         # Business logic
│       ├── repository/      # Spring Data JPA repositories
│       ├── model/           # JPA entities (Card, Transaction, Payment)
│       ├── dto/             # Request/response records
│       ├── exception/       # Global exception handler (ProblemDetail)
│       └── config/          # Security, CORS, demo data seeder
├── frontend/                # React + TypeScript UI
│   └── src/
│       ├── api/             # Axios client for the backend API
│       ├── pages/           # Dashboard, CardDetails
│       └── components/      # CardTile, PaymentForm
├── docker-compose.yml       # PostgreSQL + backend + frontend
└── .github/workflows/       # CI: Maven tests + frontend build
```

## A note on security

The demo API is intentionally open so the project runs out of the box. The security
configuration (`SecurityConfig`) documents exactly where JWT authentication would
slot in for a production version — the filter chain is already stateless, so adding
an OAuth2 resource server with JWT validation is a contained change that doesn't
touch the controllers or services.

## Future improvements

- JWT authentication and per-user card ownership
- Kafka-based event publishing for payments (payment events → notifications service)
- Pagination and filtering on the transactions endpoint
- Statement download (PDF) for a billing cycle
- Kubernetes manifests / Helm chart for the two services

## License

MIT — see [LICENSE](LICENSE).
