# ReqTrace Low-Level Design (LLD)

## 1. Package & Class Inventory

### `com.reqtrace.config`
- `SecurityConfig`: Configures `BCryptPasswordEncoder`, `AuthenticationManager`, `HttpSessionSecurityContextRepository`, URL/role rules, and JSON `401`/`403` handlers.
- `CustomUserDetailsService`: Loads active `User` records and maps `Role` to `ROLE_<NAME>` authorities.
- `DataLoader`: Startup `CommandLineRunner` ensuring default seeded users (`admin`, `analyst`, `tester`) have valid BCrypt hashes.

### `com.reqtrace.model` & `com.reqtrace.model.enums`
- Entities: `User`, `Project`, `Requirement`, `RequirementVersion`, `Clarification`, `TestCase`, `Bug`, `AuditLog`.
- Enums: `Role`, `Priority`, `RequirementStatus`, `ClarificationStatus`, `TestResult`, `BugSeverity`, `BugStatus`.

### `com.reqtrace.dto`
- `LoginRequest`, `RegisterRequest`, `UserDTO`
- `ProjectDTO`, `RequirementDTO`, `RequirementVersionDTO`, `ClarificationDTO`
- `TestCaseDTO`, `BugDTO`
- `CoverageSummaryDTO`, `TraceabilityRowDTO`

### `com.reqtrace.exception`
- `ResourceNotFoundException` (`404`)
- `InvalidStatusTransitionException` (`422`)
- `BadRequestException` (`400`)
- `GlobalExceptionHandler` (`@RestControllerAdvice`)

### `com.reqtrace.repository`
- `UserRepository`, `ProjectRepository`, `RequirementRepository`, `RequirementVersionRepository`, `ClarificationRepository`, `TestCaseRepository`, `BugRepository`, `AuditLogRepository`.

### `com.reqtrace.service`
- `AuthService`, `ProjectService`, `RequirementService`, `VersionService`, `ClarificationService`, `TestCaseService`, `BugService`, `CoverageService`, `CsvExportService`, `AuditService`.

### `com.reqtrace.controller`
- `AuthController`, `UserController`, `ProjectController`, `RequirementController`, `ClarificationController`, `TestCaseController`, `BugController`, `DashboardController`, `TraceabilityController`, `ExportController`, `AuditController`.

---

## 2. Key Method Flows

### A. Requirement Status Transition (`RequirementService.transitionStatus`)
1. Fetch `Requirement` by ID (`ResourceNotFoundException` if missing).
2. Resolve authenticated `User` via `AuthService.getCurrentUserEntity()`.
3. Validate transition against `ALLOWED_TRANSITIONS` state machine (`DRAFT -> UNDER_REVIEW -> APPROVED -> IMPLEMENTED -> VERIFIED`, plus step-back rework transitions).
4. If target status is `VERIFIED`:
   - Verify `requirement.getTestCases()` is non-empty.
   - Verify every linked `TestCase` has `resultStatus == TestResult.PASS`.
   - Query `BugRepository.countByRequirementIdAndStatus(id, BugStatus.OPEN)` and verify count is `0`.
   - Throw `InvalidStatusTransitionException` (`422`) if any check fails.
5. Update status, call `VersionService.saveNewVersion(...)` to increment `currentVersion` and insert a `RequirementVersion` row, save requirement, and record an `AuditLog` entry.

### B. Requirement Edit & Auto-Versioning (`RequirementService.update` -> `VersionService.saveNewVersion`)
1. Load `Requirement` and validate any status change.
2. Apply updated `title`, `description`, `priority`, and `updatedBy`.
3. `VersionService.saveNewVersion` increments `currentVersion` (`v -> v+1`), constructs a `RequirementVersion` snapshot with the updated attributes, author, timestamp, and `changeSummary`, and persists it.
4. Save updated `Requirement` and write `AuditLog`.

### C. Coverage & Traceability Computation (`CoverageService`)
1. `getDashboardSummary(projectId)`:
   - Queries `countTotalRequirements`, `countCoveredRequirements`, `countGroupedByStatus`, `countTotalTestCases`, `countGroupedByResult`, `countByStatusAndProject` for `OPEN`/`FIXED`/`CLOSED` bugs, and `findUncoveredRequirements`.
   - Computes percentages via `computePercentage(numerator, denominator)` rounded to 1 decimal place (returning `0.0` if denominator is `0`).
2. `getTraceabilityMatrix(projectId)`:
   - Fetches requirements with linked test cases (`findAllWithTestCases`) and groups bugs by `requirementId`.
   - Evaluates each row's `coverageHealth`:
     - `UNCOVERED` if `testCases.isEmpty()`
     - `FAILING` if any linked test is `FAIL` or any linked bug is `OPEN`
     - `VERIFIED` if requirement status is `VERIFIED`
     - `COVERED` otherwise.
