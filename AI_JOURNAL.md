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