<div align="center">

# Zafiran Client

**Back-office web app for a brokerage: client deposits, withdrawals, currency conversions and commissions, with a full audit trail.**

![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-4169E1?logo=postgresql&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-8.10-DC382D?logo=redis&logoColor=white)
![Tests](https://img.shields.io/badge/tests-132%20passing-brightgreen)

</div>

---

## Contents

- [What it does](#what-it-does)
- [How it works](#how-it-works)
- [Transaction lifecycle](#transaction-lifecycle)
- [Tech stack](#tech-stack)
- [Run locally](#run-locally)
- [Configuration](#configuration)
- [Tests](#tests)
- [Project layout](#project-layout)
- [Deployment](#deployment)
- [Further docs](#further-docs)

## What it does

| Area | Description |
|---|---|
| **Deposits** (Input) | Client funds arriving at the broker, by bank transfer or crypto |
| **Withdrawals** (Output) | Funds paid out to the client, with broker commissions applied |
| **Conversions** | Currency exchange, fiat ↔ fiat and fiat ↔ crypto |
| **Commissions** | Calculation and reporting of broker fees |
| **Requisites** | Clients' bank and crypto wallet details |
| **History** | One ledger of every money movement; every entity change is audited |
| **Reports** | Client statements exported to Excel and PDF |

Three roles share the app: **Admin** sees everything and manages users and reference data, **Broker** processes clients' operations, and **Client** sees only their own data.

## How it works

```mermaid
flowchart LR
    user(["👤 Browser<br/>Admin · Broker · Client"])

    subgraph app["Zafiran Client · Spring Boot 4.2 / Java 25"]
        direction TB
        sec["Spring Security<br/>form login, roles"]
        web["Controllers<br/>Freemarker pages + JSON API"]
        svc["Services<br/>business rules, commissions,<br/>status transitions"]
        repo["Repositories<br/>Spring Data JPA + QueryDSL"]
        audit["Hibernate Envers<br/>audit trail"]
        rep["Report writers<br/>Apache POI · iText"]
        store["File storage<br/>attachments"]
        sec --> web --> svc --> repo
        repo -.-> audit
        svc --> rep
        svc --> store
    end

    pg[("PostgreSQL 18<br/>data + *_aud tables")]
    redis[("Redis 8<br/>HTTP sessions")]
    fly["Flyway<br/>schema migrations"]
    smtp["SMTP<br/>email"]
    captcha["Google reCAPTCHA"]
    disk[("APP_DATA_DIR")]

    user <-->|HTTPS| sec
    sec <-->|Spring Session| redis
    repo <-->|JDBC| pg
    fly -->|on startup| pg
    svc -->|registration requests| smtp
    web -->|verify token| captcha
    store --> disk
```

A request passes through **Spring Security** (the session lives in Redis, so the app can scale out), reaches a **controller** that renders a Freemarker page or returns JSON for the data tables, and the **service** layer applies the business rules. Data is stored in **PostgreSQL** through JPA, and dynamic table filters are built with **QueryDSL**. Every change to an audited entity is recorded by **Hibernate Envers**. **Flyway** brings the schema up to date on startup.

## Transaction lifecycle

Deposits, withdrawals and conversions follow the same status flow, and each operation writes a paired record to `history`. A client cancellation is stored as `CANCELED_BY_CLIENT`; the diagram groups it under `CANCELED`:

```mermaid
stateDiagram-v2
    direction LR
    [*] --> NEW: client creates a request
    NEW --> CONFIRMED: broker confirms
    CONFIRMED --> EXECUTED: broker executes
    NEW --> CANCELED: canceled by broker or client
    CONFIRMED --> CANCELED
    EXECUTED --> [*]
    CANCELED --> [*]
```

## Tech stack

| Layer | Technology |
|---|---|
| Language / runtime | Java 25 (LTS) |
| Framework | Spring Boot 4.2 · Spring MVC · Spring Security 7 · Spring HATEOAS |
| Persistence | Spring Data JPA · Hibernate 7 · QueryDSL 7 (OpenFeign) · Hibernate Envers |
| Database | PostgreSQL 18 · Flyway |
| Sessions | Spring Session + Redis 8 |
| Views | Freemarker · jQuery / DataTables · Vue components |
| Reports | Apache POI 6 (Excel) · iText 5 (PDF) |
| Mapping / boilerplate | MapStruct · Lombok |
| Tests | JUnit 5 · Mockito · Testcontainers 2 · JaCoCo |
| Delivery | Docker · GitHub Actions |

## Run locally

You only need **Docker**: the build runs in a JDK 25 container, so a local JDK or Maven is not required.

**1. Start PostgreSQL and Redis**

```bash
docker run -d --name zafiran-pg -e POSTGRES_USER=zafiran -e POSTGRES_PASSWORD=localdev -e POSTGRES_DB=postgres -p 127.0.0.1:5433:5432 postgres:18
docker run -d --name zafiran-redis -p 127.0.0.1:6379:6379 redis:8.10
```

**2. Build and run the app**

```bash
docker run --rm -it --name zafiran-app --network host \
  -u "$(id -u):$(id -g)" -e HOME=/tmp \
  -v "$PWD":/app -v ~/.m2:/m2 -w /app \
  -e DB_HOST=127.0.0.1 -e DB_PORT=5433 -e DB_USER=zafiran -e DB_PASSWORD=localdev \
  -e REDIS_HOST=127.0.0.1 -e APP_DATA_DIR=/tmp/attachments -e RECAPTCHA_ENABLED=false \
  maven:3.9-eclipse-temurin-25 mvn -q -Dmaven.repo.local=/m2/repository -DskipTests spring-boot:run
```

> On SELinux hosts (Fedora, RHEL) add `--security-opt label=disable`.

**3. Open** <http://localhost:8080>. Flyway creates the schema on first start and seeds an admin account; its login is in `src/main/resources/db/migration/V1/V1.1600852251__database_initialization.sql`.

Alternatively, `docker-compose.dev.yml` starts the whole stack (app + PostgreSQL + Redis):

```bash
POSTGRES_PASSWORD=localdev docker compose -f docker-compose.yml -f docker-compose.dev.yml up --build
```

## Configuration

All settings come from environment variables. Secrets have no defaults and are never stored in the repository.

| Variable | Default | Purpose |
|---|---|---|
| `DB_HOST` / `DB_PORT` | `localhost` / `5432` | PostgreSQL address |
| `DB_USER` / `DB_PASSWORD` | — | PostgreSQL credentials |
| `REDIS_HOST` / `REDIS_PORT` | `localhost` / `6379` | Redis for HTTP sessions |
| `SMTP_HOST` / `SMTP_PORT` | `smtp.gmail.com` / `587` | Outgoing mail |
| `EMAIL_USERNAME` / `EMAIL_PASSWORD` | — | Mail account |
| `EMAIL_RECIPIENT` | `manager@zafiran.kg` | Where registration requests are sent |
| `RECAPTCHA_SECRET_KEY` | — | reCAPTCHA server key for the registration form |
| `RECAPTCHA_ENABLED` | `true` | Set `false` to skip reCAPTCHA locally |
| `APP_DATA_DIR` | — | Folder for uploaded attachments |

## Tests

```bash
docker run --rm --network host \
  -u "$(id -u):$(id -g)" -e HOME=/tmp --group-add "$(stat -c %g /var/run/docker.sock)" \
  -v /var/run/docker.sock:/var/run/docker.sock \
  -v "$PWD":/app -v ~/.m2:/m2 -w /app \
  maven:3.9-eclipse-temurin-25 mvn -B -Dmaven.repo.local=/m2/repository clean verify
```

132 tests: unit tests for services, controllers, forms and money math, plus integration tests against a real PostgreSQL 18 started by Testcontainers (this is why the Docker socket is mounted). The coverage report is written to `target/site/jacoco/`, and `./coverage.sh` prints a summary.

## Project layout

```text
src/main/java/kg/addtech/brokersclient/
├── configuration/   Spring config, security, MVC, i18n
├── controller/      web/ — pages, api/ — JSON for data tables
├── service/         business logic: inputs, outputs, conversions, commissions, history, reports
├── repository/      Spring Data JPA + QueryDSL
├── entity/          JPA entities (audited with Envers)
├── form/ dto/       request forms and transfer objects
├── assembler/       entity → API resource mapping
├── table/           server-side DataTables builders
├── storage/         attachment storage
└── validator/       form validation
src/main/resources/
├── db/migration/    Flyway SQL migrations
├── templates/       Freemarker views
└── assets/          static JS / CSS
```

## Deployment

```mermaid
flowchart LR
    dev["git push → main"] --> ci["GitHub Actions<br/>build + test on JDK 25"]
    ci --> jar["executable jar"]
    jar -->|scp over SSH| srv["server<br/>/opt/zafiran-client/releases"]
    srv --> svc["systemd service restart<br/>(previous release kept for rollback)"]
```

Every push and pull request runs `ci.yml`. A push to `main` runs `deploy.yml`, which needs the `DEPLOY_HOST`, `DEPLOY_USER`, `DEPLOY_PORT` and `DEPLOY_SSH_KEY` repository secrets and **Java 25 on the server**. Details are in [docs/deployment.md](docs/deployment.md).

## Further docs

Detailed documentation (in Russian) lives in [`docs/`](docs/README.md): [architecture](docs/architecture.md), [domain model](docs/domain-model.md), [HTTP API](docs/api.md), [database](docs/database.md), [security](docs/security.md), [deployment](docs/deployment.md).
