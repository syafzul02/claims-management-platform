# Claims Management Platform

A full-stack insurance claims management platform developed
as part of a technical take-home assessment.

The application centralises motor and property insurance claims,
allowing claimants to track their submissions and claims officers
to manage assessments, decisions and settlements.

## Features

### Claimant Portal

- Submit motor and property insurance claims
- View submitted claims and their current status
- Respond to additional information requests
- View claim assessment decisions
- Track claim history

### Staff Portal

- View the claims queue
- Assign claims to officers
- Request additional information
- Approve and reject claims
- Record full settlements
- Monitor team workload
- View outstanding estimated liability by currency

## Technology Stack

| Layer | Technology |
|---|---|
| Frontend | Angular, TypeScript |
| Backend | Java 17, Spring Boot |
| Database | H2 |
| Persistence | Spring Data JPA, Hibernate |
| Authentication | Spring Security, HTTP Basic |
| Messaging | Apache Kafka |
| Backend Testing | JUnit, Spring Boot Integration Tests |
| Frontend Testing | Vitest |
| Infrastructure | Docker Compose |
| Build Tools | Maven, npm |

## Architecture

The backend uses a modular monolith architecture, separating
claims management, authentication, reporting and messaging.

REST APIs support operations requiring immediate feedback,
while Kafka handles asynchronous claim lifecycle events.

```mermaid
flowchart TD
    A[Angular Application] -->|REST API| B[Spring Boot]
    B --> C[Claims and Security Modules]
    C --> D[H2 Database]
    C -->|After transaction commit| E[Kafka Producer]
    E --> F[Claim Status Events Topic]
    F --> G[Notification Consumer]
```

## Claim Lifecycle

```mermaid
flowchart TD
    A[Submitted] --> B[Under Review]
    B --> C[Awaiting Information]
    C --> B
    B --> D[Approved]
    B --> E[Rejected]
    D --> F[Settled]
```

Business rules are validated on the server. Concurrent claim
updates are handled through JPA optimistic locking.

Claim history and status updates are recorded within the same
database transaction.

## Local Setup

### Prerequisites

- Java 17 or later
- Maven 3.9 or later
- Node.js 24
- npm
- Docker with Docker Compose (for Kafka)

### 1. Start Kafka

From the repository root:

```bash
docker compose up -d
```

Verify:

```bash
docker compose ps
```

### 2. Start the Backend

Open a terminal from the repository root:

```bash
cd backend
KAFKA_ENABLED=true mvn spring-boot:run
```

The backend is available at:

http://localhost:8080

Health check:

http://localhost:8080/api/health

To run the application without Kafka:

```bash
mvn spring-boot:run
```

Kafka messaging is disabled by default.

### 3. Start the Frontend

Open a separate terminal from the repository root:

```bash
cd frontend
npm ci
npm start
```

Open:

http://localhost:4200

The Angular development proxy forwards API requests to Spring Boot.

## Demonstration Accounts

| Role | Email | Password |
|---|---|---|
| Claimant | claimant@example.com | claimant-demo |
| Claimant | claimant2@example.com | claimant-demo |
| Staff | officer@example.com | officer-demo |
| Staff | officer2@example.com | officer-demo |

These accounts are intended for local demonstration only.
Passwords can be overridden through environment variables.
Do not use the default credentials for public deployment.

## API Endpoints

### Authentication

| Method | Endpoint |
|---|---|
| GET | /api/auth/me |

### Claimant

| Method | Endpoint |
|---|---|
| POST | /api/claims |
| GET | /api/claims/my |
| GET | /api/claims/{id} |
| GET | /api/claims/{id}/history |
| GET | /api/claims/{id}/information-requests |
| POST | /api/claims/{id}/information-requests/{requestId}/respond |

### Staff

| Method | Endpoint |
|---|---|
| GET | /api/staff/claims |
| GET | /api/staff/claims/{id} |
| POST | /api/staff/claims/{id}/assign |
| POST | /api/staff/claims/{id}/approve |
| POST | /api/staff/claims/{id}/reject |
| POST | /api/staff/claims/{id}/settle |
| GET | /api/staff/claims/{id}/history |
| GET | /api/staff/claims/{id}/information-requests |
| POST | /api/staff/claims/{id}/information-requests |
| GET | /api/staff/dashboard/summary |

## Kafka Event Processing

Topic: `claim-status-events`

Events are published after successful database transactions.
The claim ID is used as the Kafka message key.

A notification consumer demonstrates asynchronous processing
by receiving and logging claim lifecycle events.

To monitor new events:

```bash
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 \
  --topic claim-status-events \
  --property print.key=true
```

Kafka payloads exclude claimant email addresses, incident
descriptions and financial details.

## Testing

### Backend

```bash
cd backend
mvn test
```

Integration tests cover authentication, authorisation, request
validation, claim ownership, lifecycle transitions and audit history.

The tests use an isolated in-memory database with Kafka disabled.

### Frontend

```bash
cd frontend
npm test -- --watch=false
```

Frontend tests cover the login interface, successful claimant
authentication and invalid credentials.

### Production Build

```bash
cd frontend
npm run build
```

Kafka integration and the complete user journey were also
verified manually.

## Key Engineering Decisions

- Modular monolith to reduce infrastructure complexity.
- H2 file-based database for straightforward local development.
- REST for synchronous operations and Kafka for business events.
- BigDecimal for monetary calculations.
- Outstanding liability grouped by currency to avoid incorrect
  aggregation of different currencies.
- Backend-enforced role and claim ownership checks.
- Optimistic locking to prevent conflicting concurrent updates.
- Claim identifiers as Kafka message keys.

## Limitations and Future Improvements

The application is an assessment-level MVP.

Future improvements include:

- PostgreSQL and database migrations using Flyway.
- Production identity provider integration, HTTPS and appropriate
  browser security protections.
- Transactional outbox for reliable Kafka event delivery.
- Idempotent event consumers, retries and dead-letter handling.
- Actual email or SMS notification integration.
- Database-level reporting aggregation.
- Dedicated settlement timestamp and partial settlement support.
- Advanced insurance reserving rules.
- Document attachments and policy verification.

## AI Working Journal

See [AI_JOURNAL.md](AI_JOURNAL.md) for the development process,
AI-assisted decisions, challenges and verification.
