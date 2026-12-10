# LedgerFlow — Real-Time Payment Processing & Fraud Detection Platform

![Java 17](https://img.shields.io/badge/Java-17-007396?logo=openjdk&logoColor=white)
![Spring Boot 3](https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=black)
![TypeScript](https://img.shields.io/badge/TypeScript-5-3178C6?logo=typescript&logoColor=white)
![Kafka](https://img.shields.io/badge/Apache_Kafka-3.8-231F20?logo=apachekafka&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![CI](https://img.shields.io/badge/CI-GitHub_Actions-2088FF?logo=githubactions&logoColor=white)
![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)

> **One-line pitch:** A real-time payment platform that settles transfers exactly once — with idempotency keys, a double-entry ledger, and a Kafka-driven fraud engine that holds risky payments before money moves.

## Why this matters

Payments are the hardest "easy" problem in backend engineering: a retried request must never double-charge, a crash mid-transfer must never lose money, and fraud has to be caught *before* settlement, not after. LedgerFlow implements all three — idempotent payments, atomic double-entry posting, and synchronous + asynchronous fraud screening — in a runnable Spring Boot + React system, not a slide deck.

## Features

- **Idempotent payments** — client-supplied idempotency keys backed by a unique DB constraint; replays return the original payment, never a second debit.
- **Double-entry ledger** — every completed payment writes a DEBIT leg and a CREDIT leg for the same amount in one transaction, so the ledger always balances.
- **Balance validation** — insufficient funds returns 422 and moves no money.
- **Rule-based fraud engine** — transparent, scored 0–100: amount threshold, velocity (5+ payments in 10 min), geo anomaly, device anomaly, round-amount structuring hint. Score ≥ 50 raises an alert; ≥ 80 holds the payment for review.
- **Kafka event streaming** — every payment publishes a `payment-events` event; a consumer re-scores asynchronously so rules can evolve after settlement.
- **JWT security** — stateless Spring Security with a demo login (`demo` / `demo1234`).
- **Flyway migrations** — versioned schema plus seed accounts and a seed payment, so the first run is non-empty.
- **Fintech dashboard** — total volume, success rate, fraud-risk chart, payments list + detail, create-payment form, and a fraud-alerts queue with triage actions. Falls back to labelled demo data when the backend is down.

## Architecture

```mermaid
flowchart LR
    UI[React Dashboard] -->|REST + JWT| API[Payment Service<br/>Spring Boot 3.3]
    API -->|JPA / Flyway| DB[(PostgreSQL 16<br/>accounts · payments<br/>transactions · fraud_alerts)]
    API -->|publish| K[(Kafka — payment-events)]
    K -->|consume| FRAUD[Fraud Service<br/>async re-score + alerts]
    FRAUD --> DB
```

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for design decisions, the idempotency and saga/outbox discussion, fraud rules, and scaling notes.

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.3, Spring Data JPA, Spring Security (JWT), Spring Kafka |
| Database | PostgreSQL 16, Flyway |
| Messaging | Apache Kafka 3.8 (KRaft, no ZooKeeper) |
| Frontend | React 18, TypeScript, Vite, Tailwind CSS, React Router |
| Testing | JUnit 5, Mockito |
| DevOps | Docker Compose, GitHub Actions CI |

## API endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/auth/login` | Demo login, returns a JWT (`demo` / `demo1234`) |
| POST | `/api/v1/payments` | Create a payment (idempotent) — 201 completed, 202 held for review |
| GET | `/api/v1/payments/{id}` | Get one payment |
| GET | `/api/v1/accounts/{id}` | Get one account |
| GET | `/api/v1/accounts/{id}/transactions` | Paginated transaction history for an account |
| GET | `/api/v1/fraud/alerts` | List fraud alerts (optional `?status=OPEN`) |
| GET | `/api/v1/fraud/alerts/summary` | Open/total alert counts |
| PATCH | `/api/v1/fraud/alerts/{id}?status=RESOLVED` | Triage an alert |

Example — create a payment:

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"demo","password":"demo1234"}' | python3 -c 'import sys,json;print(json.load(sys.stdin)["token"])')

curl -X POST http://localhost:8080/api/v1/payments \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{
    "idempotencyKey": "pay-2026-0001",
    "sourceAccountNumber": "LF-100001",
    "destinationAccountNumber": "LF-100003",
    "amount": 250.00,
    "currency": "USD",
    "description": "Invoice payment",
    "deviceId": "device-web-01",
    "countryCode": "US"
  }'
```

Try a held payment: amount `18400`, country `NG`, no device ID — the fraud engine scores it 80+ and returns `HELD_FOR_REVIEW` with no money moved.

## How to run

### Option A — Docker Compose (recommended)

```bash
docker compose up --build
# Frontend → http://localhost:5173
# Backend  → http://localhost:8080
```

### Option B — local dev

```bash
# Terminal 1 — Postgres + Kafka only
docker compose up postgres kafka

# Terminal 2 — backend
cd backend && mvn spring-boot:run

# Terminal 3 — frontend
cd frontend && npm install && npm run dev
# → http://localhost:5173 (proxies /api to the backend)
```

Seed accounts: `LF-100001` ($250,000), `LF-100002` ($120,000), `LF-100003` ($85,000), `LF-100004` ($42,000). All demo data — no real money, no real people.

## Project structure

```
ledgerflow-payments/
├── backend/                          # Spring Boot 3.3, Java 17, Maven
│   ├── src/main/java/com/ledgerflow/
│   │   ├── config/                   # SecurityConfig, KafkaConfig
│   │   ├── security/                 # JwtUtil, JwtAuthenticationFilter
│   │   ├── model/                    # Account, Payment, Transaction, FraudAlert
│   │   ├── repository/               # Spring Data JPA repositories
│   │   ├── service/                  # PaymentService, FraudService
│   │   ├── kafka/                    # PaymentEvent, producer, consumer
│   │   ├── controller/               # Payment, Account, Fraud, Auth controllers
│   │   ├── dto/                      # Records: PaymentRequest/Response, …
│   │   └── exception/                # GlobalExceptionHandler + domain exceptions
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── db/migration/V1__init.sql # Schema + seed data (Flyway)
│   └── src/test/java/com/ledgerflow/service/
│       ├── PaymentServiceTest.java
│       └── FraudServiceTest.java
├── frontend/                         # React 18 + TypeScript + Vite + Tailwind
│   └── src/
│       ├── api/client.ts             # fetch client + mock-data fallback
│       ├── components/               # Layout, StatCard, StatusBadge
│       ├── pages/                    # Dashboard, Payments, CreatePayment, FraudAlerts
│       └── data/mock.ts              # Labelled demo data (backend offline only)
├── docs/ARCHITECTURE.md
├── docker-compose.yml                # postgres:16, kafka (KRaft), backend, frontend
└── .github/workflows/ci.yml
```

## Testing

```bash
cd backend && mvn test        # PaymentServiceTest + FraudServiceTest (JUnit 5 + Mockito)
cd frontend && npm run build  # TypeScript + Vite production build
```

Covered: double-entry posting, idempotent replay (no second debit), insufficient funds, fraud-hold with no money moved, each fraud rule in isolation, and alert creation. Integration tests against Testcontainers (PostgreSQL + Kafka) are on the roadmap, not yet implemented.

## Roadmap

- [ ] Transactional outbox pattern — guaranteed Kafka delivery after DB commit
- [ ] Optimistic locking (`@Version`) on `Account` for hot-account concurrency
- [ ] `GET /api/v1/payments` list endpoint (the UI currently derives its list from seed data)
- [ ] Testcontainers integration tests (PostgreSQL + Kafka)
- [ ] WebSocket / SSE live feed for new payments and alerts
- [ ] Prometheus metrics + Grafana dashboard
- [ ] ML-based anomaly scoring alongside the rule engine

## What is implemented vs. roadmap

Honest scope: the payment flow, ledger, fraud rules, Kafka publish/consume, JWT auth, Flyway seeds, dashboard, and unit tests are implemented and runnable. The roadmap items above are **not** implemented yet. There are no production users and no real money involved.

---

## Author

**Anudeep S** — Senior Full Stack Developer, 7+ years, enterprise Telecom / Banking / Government

- 📍 Atlanta, Georgia · ✉️ anudeeps0525@gmail.com · 📞 (872) 261-2345
- 🔗 LinkedIn: https://www.linkedin.com/in/anudeep-s-soma0525/
- 📄 Résumé: [link to résumé — add your hosted résumé URL here]
- 🎓 MS Applied Computer Science, Northwest Missouri State · OCJP · AWS Certified Developer – Associate · Azure AZ-900
- Experience: AT&T (Oct 2025–Present), Verizon (Feb 2024–Sep 2025), New Jersey Dept. of Labor (Dec 2022–Jan 2024), Wells Fargo (May–Nov 2022), Cohesity (Jun 2020–Jul 2021)
- Core stack: Java 8/11/17, Spring Boot, Spring Security, OAuth 2.0 / JWT, React.js + TypeScript, Tailwind, Redux Toolkit, GraphQL + REST, Kafka + RabbitMQ, Oracle / SQL Server / PostgreSQL / MongoDB / Redis, Azure (AKS, App Services, Functions) + AWS (EC2, S3, Lambda), Docker, Kubernetes, Helm, Terraform, GitHub Actions, Prometheus / Grafana, JUnit / Mockito

> **Note:** LedgerFlow is a personal portfolio / open-source project built by Anudeep S. It was **not** built at, for, or on behalf of AT&T, Verizon, Wells Fargo, or any other employer, and it is not production work for any of them.

## License

MIT — see [LICENSE](LICENSE).
