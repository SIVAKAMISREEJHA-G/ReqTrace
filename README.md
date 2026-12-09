# ReqTrace — Requirements Traceability & Test Coverage Tool

ReqTrace is a full-stack enterprise Requirements Traceability & QA Governance web application built with **Java 17**, **Spring Boot 3**, **MySQL 8 / H2**, **Spring Security**, and **Vanilla JavaScript + Chart.js**.

Business analysts author versioned project requirements, resolve stakeholder clarifications, link requirements to test cases (many-to-many), and monitor real-time coverage, failing tests, and open defects from a live traceability matrix and analytics dashboard.

---

## Key Features

- **Role-Based Session Authentication**: Registration, login, logout, BCrypt password hashing, HTTP session cookies, and granular authorization (`ADMIN`, `ANALYST`, `TESTER`).
- **Project Management**: Organize requirements, test cases, and defects under distinct projects (`ECOM`, `PAY`, etc.).
- **Versioned Requirements & Workflow**: Auto-generated requirement codes (`REQ-001`...), priority levels (`HIGH`/`MEDIUM`/`LOW`), and an enforced lifecycle workflow (`DRAFT -> UNDER_REVIEW -> APPROVED -> IMPLEMENTED -> VERIFIED`). Every edit automatically records a snapshot in `requirement_versions`.
- **Verification Gate Enforcement**: Requirements cannot transition to `VERIFIED` unless at least one test case is linked, all linked test cases have status `PASS`, and zero `OPEN` bugs exist.
- **Clarifications Thread**: Raise questions on requirements (`OPEN`), provide answers (`ANSWERED`), and close resolved threads (`CLOSED`).
- **Test Cases & Bug Tracking**: Create test cases (`TC-001`...), map them many-to-many with requirements, record `PASS`/`FAIL`/`NOT_RUN` execution results, and log severity-tagged bugs (`BUG-001`...) linked to both requirements and test cases.
- **Traceability Matrix & CSV Export**: Colour-coded Requirement -> Test Cases -> Bugs matrix (`COVERED`/`VERIFIED` green, `UNCOVERED` amber, `FAILING` red) with one-click RFC 4180 CSV download.
- **Live Coverage Dashboard**: SQL-backed KPI cards (`"13 of 15 requirements tested, 2 uncovered"`), Chart.js visualizations (Coverage Doughnut, Requirements by Status, Test Results), and an actionable Uncovered Requirements queue.
- **Audit Log & Admin Governance**: Immutable audit trail recording actor, entity, action, and timestamp, plus an Admin user/role management console.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language & Build | Java 17, Maven 3.8+ |
| Backend Framework | Spring Boot 3.3.6 (Web, Data JPA, Security, Validation) |
| Database | MySQL 8 (production/default) & H2 in-memory MySQL mode (`dev` profile) |
| Frontend | HTML5, CSS3, Vanilla JavaScript (`fetch` API), Chart.js 4 |
| Testing | JUnit 5, Mockito, Spring MockMvc |

---

## Entity-Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ PROJECTS : creates
    USERS ||--o{ REQUIREMENTS : authors
    USERS ||--o{ REQUIREMENT_VERSIONS : edits
    USERS ||--o{ CLARIFICATIONS : asks_or_answers
    USERS ||--o{ TEST_CASES : creates
    USERS ||--o{ BUGS : reports

    PROJECTS ||--o{ REQUIREMENTS : contains
    PROJECTS ||--o{ TEST_CASES : contains

    REQUIREMENTS ||--o{ REQUIREMENT_VERSIONS : tracks_history
    REQUIREMENTS ||--o{ CLARIFICATIONS : has_threads
    REQUIREMENTS ||--o{ BUGS : blocks_verification

    REQUIREMENTS }o--o{ TEST_CASES : requirement_test_map
    TEST_CASES ||--o{ BUGS : triggers
```

---

## Screenshots

> Add UI captures to `docs/screenshots/` after launching the application:
> - `docs/screenshots/login.png` — Split-screen authentication view
> - `docs/screenshots/dashboard.png` — Coverage KPIs, Chart.js graphs & uncovered list
> - `docs/screenshots/requirement-detail.png` — Workflow stepper, versions, clarifications & linked tests
> - `docs/screenshots/traceability-matrix.png` — Colour-coded traceability matrix & CSV export

---

## Quick Start

See [HOW_TO_RUN.md](HOW_TO_RUN.md) for step-by-step instructions (both H2 zero-setup `dev` mode and MySQL 8 setup).
