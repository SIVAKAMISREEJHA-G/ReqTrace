# ReqTrace Architecture

## 1. Layered Architecture
ReqTrace follows a strict 4-tier architecture separating presentation, HTTP orchestration, business rules, and persistence:

1. **Presentation Layer (`src/main/resources/static/`)**:
   - Multi-page HTML5 + CSS3 + Vanilla JS (`fetch` API) application.
   - Chart.js renders live coverage, status distribution, and test execution charts.
   - Shared `api.js`, `auth.js`, and `utils.js` handle session checks, 401 redirects, role-aware UI controls, and toast notifications.

2. **Controller Layer (`com.reqtrace.controller`)**:
   - Exposes REST endpoints under `/api/**`, validates incoming DTOs via `@Valid`, enforces RBAC via `@PreAuthorize`, and delegates to services.
   - `GlobalExceptionHandler` (`@RestControllerAdvice`) translates domain and validation exceptions into consistent JSON error payloads with accurate HTTP status codes (`400`, `401`, `403`, `404`, `422`, `500`).

3. **Service Layer (`com.reqtrace.service`)**:
   - Encapsulates transactional boundaries (`@Transactional`) and all domain invariants:
     - `RequirementService` & `VersionService`: sequential code generation (`REQ-xxx`), automatic version snapshot creation, and `VERIFIED` gate validation.
     - `CoverageService`: SQL-driven aggregation for dashboard KPIs and traceability matrix health (`UNCOVERED`, `FAILING`, `COVERED`, `VERIFIED`).
     - `CsvExportService`: RFC 4180 CSV generation.
     - `AuditService`: records every create/update/link/status mutation.

4. **Repository & Database Layer (`com.reqtrace.repository`, `com.reqtrace.model`)**:
   - Spring Data JPA repositories backed by normalized relational tables in MySQL 8 (or H2 in `dev` mode).
   - Hibernate `ddl-auto=validate` guarantees entity mappings match `schema.sql`.

---

## 2. Request Flow Diagram

```mermaid
flowchart LR
    UI["Browser UI (HTML5 + Fetch JS)"] -->|Session Cookie + JSON| SEC["Spring Security FilterChain"]
    SEC -->|Authorized Role| CTRL["REST Controller (@Valid + @PreAuthorize)"]
    CTRL -->|DTO| SVC["Service Layer (@Transactional)"]
    SVC -->|JPA / JPQL| REPO["Spring Data Repositories"]
    REPO -->|JDBC| DB[("MySQL 8 / H2")]
    SVC -->|Logs Mutation| AUDIT["AuditService -> audit_log"]
    CTRL -.->|Exception| ADV["GlobalExceptionHandler (@RestControllerAdvice)"]
```

---

## 3. Key Design Decisions

- **Session-Based Security with `HttpSessionSecurityContextRepository`**: Chosen over stateless JWT so standard browser `fetch` calls and file downloads (`/api/export/traceability.csv`) inherit HTTP-only `JSESSIONID` cookies seamlessly without exposing tokens to `localStorage` XSS risks.
- **SQL-Driven Dashboard Aggregation**: All KPIs and chart breakdowns come directly from JPQL aggregate queries (`COUNT`, `GROUP BY`, `LEFT JOIN FETCH`, `IS EMPTY`) rather than hardcoded figures or loading unnecessary rows.
- **Database Schema First (`schema.sql` + `ddl-auto=validate`)**: Maintaining explicit DDL scripts in `database/schema.sql` and `src/main/resources/schema.sql` ensures deterministic indexes, unique constraints, and foreign key cascades across both MySQL 8 and H2 (`MODE=MySQL`).
- **Automated Version Snapshots**: Rather than relying on callers to remember to write history, `RequirementService` delegates every creation and edit to `VersionService`, keeping `requirements.current_version` and `requirement_versions` strictly consistent inside one database transaction.
