# AI Working Journal

## Entry 01 — Assessment Analysis and Environment Setup

**Date:** 19 December 2026

### AI Assistance

- Analysed the assessment requirements.
- Discussed technology and architecture options.
- Received guidance on configuring the Java environment
  and initialising the Spring Boot project.

### Decisions

- Selected Java Spring Boot because of my previous
  enterprise API development and integration experience.
- Planned a modular monolith to reduce infrastructure
  complexity within the assessment time limit.
- Selected H2 for straightforward local database setup.
- Used a single Git repository for frontend and backend.

### Challenges and Adjustments

- Java 21 installation was unsuccessful.
- Proposed Homebrew as an alternative installation method.
- Successfully installed Java 17 using Homebrew.
- Selected Spring Boot 4.2.1 based on the available
  stable versions in Spring Initializr.

### Verification

- Verified Java 17 and Maven compatibility.
- Started the Spring Boot application successfully.
- Confirmed HTTP response from localhost:8080.
- Received the expected HTTP 404 response because
  no application endpoints have been implemented yet.

  ## Entry 02 — Backend Domain and Architecture

### AI Assistance

Asked AI to guide the implementation of the claims domain,
REST APIs and modular backend architecture.

### Accepted Decisions

- Used separate controller, service, repository, entity
  and DTO layers.
- Used explicit claim lifecycle states.
- Used BigDecimal for financial amounts.
- Added server-side validation for status transitions.
- Used JPA optimistic locking to detect concurrent updates.

### Reasoning

The assessment prioritised backend quality. The implementation
focused on business rules, data integrity and maintainability
before proceeding to the frontend.

### Verification

Tested claim submission, assignment, approval, rejection,
settlement and additional information requests using REST APIs.


## Entry 03 — Security and Reporting

### AI Assistance

Asked AI to assist with role-based access control, audit history
and dashboard aggregation.

### Decisions

- Replaced temporary hardcoded controller identities with
  authenticated user identities.
- Used in-memory demonstration accounts to reduce setup complexity.
- Enforced claimant ownership and officer assignment validation.
- Grouped outstanding financial liability by currency.
- Recorded claim status transitions in a separate history table.

### Challenges

Existing claims initially returned an empty history array because
they were created before the audit feature was implemented.

### Verification

Created a new claim and verified that submission and assignment
produced two historical records.


## Entry 04 — Kafka Integration

### AI Assistance

Asked AI to help configure a local Kafka broker and implement
a producer and consumer in Spring Boot.

### Challenges and Adjustments

- Docker initially failed because the OrbStack engine was not
  running. Started OrbStack and verified the Kafka container.
- Maven was initially executed from the repository root instead
  of the backend directory.
- Incremental changes to ClaimService caused compilation errors.
  Consolidated the service implementation and compiled again.

### Decisions

- Published lifecycle events after successful database commits.
- Used claim IDs as message keys.
- Kept Kafka optional for local development and automated tests.
- Used a logging consumer to demonstrate asynchronous processing.

### Trade-off

Publishing after commit avoids publishing events for rolled-back
claims, but it does not guarantee event delivery.

A transactional outbox would be a production improvement.


## Entry 05 — Angular Frontend

### AI Assistance

Asked AI to explain Angular concepts using comparisons with React
and assist with the implementation of frontend components.

### Decisions

- Used one Angular application for claimant and staff roles.
- Used typed API contracts and a shared HTTP service.
- Configured a development proxy to connect to Spring Boot.
- Prioritised claim workflow functionality over extensive UI design.
- Used a shared claim details panel for assessment actions
  and information requests.

### Verification

Tested the login, claim submission, assignment, information
exchange and assessment workflow through the Angular interface.


## Entry 06 — Testing and Final Review

### AI Assistance

Requested backend integration tests and frontend tests covering
the main functional and security requirements.

### Verification

- Executed Maven automated tests.
- Executed Angular automated tests.
- Generated the Angular production build.
- Manually tested Kafka publishing and consumption.
- Verified local Git ignore rules for database and build outputs.

### Reflection

AI accelerated code generation and troubleshooting.
I reviewed the suggested implementation, executed the application
incrementally and verified functionality before moving to
the next stage.