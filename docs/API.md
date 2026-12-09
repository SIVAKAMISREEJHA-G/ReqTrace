# ReqTrace REST API Reference

All `/api/**` endpoints use JSON payloads and HTTP session cookies (`JSESSIONID`) except CSV export (`text/csv`). Unauthenticated requests to protected endpoints return `401 Unauthorized`; insufficient role permissions return `403 Forbidden`.

---

## 1. Authentication (`/api/auth`)

### `POST /api/auth/login`
- **Role**: Public
- **Request**:
  ```json
  { "username": "analyst", "password": "Analyst@123" }
  ```
- **Response (`200 OK`)**:
  ```json
  {
    "id": 2,
    "username": "analyst",
    "email": "analyst@reqtrace.io",
    "fullName": "Marcus Chen",
    "role": "ANALYST",
    "active": true
  }
  ```

### `POST /api/auth/register`
- **Role**: Public (`ADMIN` self-registration is blocked)
- **Request**:
  ```json
  {
    "username": "qa_lead",
    "email": "qalead@reqtrace.io",
    "password": "Password@123",
    "fullName": "QA Lead",
    "role": "TESTER"
  }
  ```
- **Response (`201 Created`)**: `UserDTO`

### `POST /api/auth/logout`
- **Role**: Authenticated
- **Response (`200 OK`)**: `{ "message": "Logged out successfully" }`

### `GET /api/auth/me`
- **Role**: Authenticated
- **Response (`200 OK`)**: Current `UserDTO`

---

## 2. User Administration (`/api/users`)

### `GET /api/users`
- **Role**: `ADMIN`
- **Response (`200 OK`)**: Array of `UserDTO`

### `POST /api/users`
- **Role**: `ADMIN` (allows creating `ADMIN`, `ANALYST`, or `TESTER`)
- **Request**: `RegisterRequest`
- **Response (`201 Created`)**: `UserDTO`

### `PATCH /api/users/{id}/role`
- **Role**: `ADMIN`
- **Request**: `{ "role": "ANALYST" }`
- **Response (`200 OK`)**: Updated `UserDTO`

### `PATCH /api/users/{id}/status`
- **Role**: `ADMIN`
- **Request**: `{ "active": false }`
- **Response (`200 OK`)**: Updated `UserDTO`

---

## 3. Projects (`/api/projects`)

### `GET /api/projects`
- **Role**: Authenticated
- **Response (`200 OK`)**: Array of `ProjectDTO` (includes `requirementCount`)

### `GET /api/projects/{id}`
- **Role**: Authenticated
- **Response (`200 OK`)**: `ProjectDTO`

### `POST /api/projects`
- **Role**: `ADMIN`, `ANALYST`
- **Request**:
  ```json
  {
    "projectKey": "BILLING",
    "name": "Billing & Subscriptions",
    "description": "Recurring invoice engine"
  }
  ```
- **Response (`201 Created`)**: `ProjectDTO`

### `PUT /api/projects/{id}`
- **Role**: `ADMIN`, `ANALYST`
- **Request**: `ProjectDTO`
- **Response (`200 OK`)**: `ProjectDTO`

### `DELETE /api/projects/{id}`
- **Role**: `ADMIN`
- **Response (`204 No Content`)**

---

## 4. Requirements & Versioning (`/api/requirements`)

### `GET /api/requirements`
- **Role**: Authenticated
- **Query Params**: `projectId`, `status`, `priority`, `keyword`
- **Response (`200 OK`)**: Array of `RequirementDTO`

### `GET /api/requirements/{id}`
- **Role**: Authenticated
- **Response (`200 OK`)**: `RequirementDTO`

### `POST /api/requirements`
- **Role**: `ADMIN`, `ANALYST`
- **Request**:
  ```json
  {
    "projectId": 1,
    "title": "One-Click Reorder",
    "description": "Shoppers can reorder any past order in one click.",
    "priority": "MEDIUM"
  }
  ```
- **Response (`201 Created`)**: `RequirementDTO` (auto-generates `REQ-016` and version `1`)

### `PUT /api/requirements/{id}`
- **Role**: `ADMIN`, `ANALYST`
- **Request**: `RequirementDTO` (including optional `changeSummary`)
- **Response (`200 OK`)**: Updated `RequirementDTO` (automatically increments `currentVersion` and saves snapshot in `requirement_versions`)

### `PATCH /api/requirements/{id}/status`
- **Role**: `ADMIN`, `ANALYST`
- **Request**: `{ "status": "VERIFIED" }`
- **Response (`200 OK`)**: Updated `RequirementDTO`
- **Error (`422 Unprocessable Entity`)**: Returned if workflow transition is invalid or target is `VERIFIED` while tests are missing/not `PASS` or an `OPEN` bug exists.

### `GET /api/requirements/{id}/versions`
- **Role**: Authenticated
- **Response (`200 OK`)**: Array of `RequirementVersionDTO` ordered newest first

### `DELETE /api/requirements/{id}`
- **Role**: `ADMIN`, `ANALYST`
- **Response (`204 No Content`)**

---

## 5. Clarifications (`/api/requirements/{reqId}/clarifications`, `/api/clarifications`)

### `GET /api/requirements/{reqId}/clarifications`
- **Role**: Authenticated
- **Response (`200 OK`)**: Array of `ClarificationDTO`

### `POST /api/requirements/{reqId}/clarifications`
- **Role**: `ADMIN`, `ANALYST`, `TESTER`
- **Request**: `{ "question": "Does this apply to guest checkouts?" }`
- **Response (`201 Created`)**: `ClarificationDTO` (`status: OPEN`)

### `PUT /api/clarifications/{id}/answer`
- **Role**: `ADMIN`, `ANALYST`
- **Request**: `{ "answer": "Yes, guest checkouts are included." }`
- **Response (`200 OK`)**: `ClarificationDTO` (`status: ANSWERED`)

### `PATCH /api/clarifications/{id}/close`
- **Role**: `ADMIN`, `ANALYST`
- **Response (`200 OK`)**: `ClarificationDTO` (`status: CLOSED`)

---

## 6. Test Cases & Linking (`/api/testcases`, `/api/requirements/{reqId}/testcases`)

### `GET /api/testcases`
- **Role**: Authenticated
- **Query Params**: `projectId`, `resultStatus` (`PASS`, `FAIL`, `NOT_RUN`)
- **Response (`200 OK`)**: Array of `TestCaseDTO`

### `GET /api/testcases/{id}`
- **Role**: Authenticated
- **Response (`200 OK`)**: `TestCaseDTO`

### `GET /api/requirements/{reqId}/testcases`
- **Role**: Authenticated
- **Response (`200 OK`)**: Linked `TestCaseDTO` list

### `POST /api/testcases`
- **Role**: `ADMIN`, `TESTER`
- **Request**:
  ```json
  {
    "projectId": 1,
    "title": "Verify Reorder Out-of-Stock Handling",
    "steps": "1. Open past order\n2. Click Reorder",
    "expectedResult": "Available items added; OOS items flagged",
    "resultStatus": "PASS",
    "linkedRequirementIds": [1, 3]
  }
  ```
- **Response (`201 Created`)**: `TestCaseDTO`

### `PUT /api/testcases/{id}`
- **Role**: `ADMIN`, `TESTER`
- **Request**: `TestCaseDTO`
- **Response (`200 OK`)**: `TestCaseDTO`

### `PATCH /api/testcases/{id}/result`
- **Role**: `ADMIN`, `TESTER`
- **Request**: `{ "resultStatus": "FAIL" }`
- **Response (`200 OK`)**: `TestCaseDTO`

### `POST /api/requirements/{reqId}/testcases/{tcId}`
- **Role**: `ADMIN`, `ANALYST`, `TESTER`
- **Response (`200 OK`)**: `{ "message": "Test case linked successfully" }`

### `DELETE /api/requirements/{reqId}/testcases/{tcId}`
- **Role**: `ADMIN`, `ANALYST`, `TESTER`
- **Response (`204 No Content`)**

### `DELETE /api/testcases/{id}`
- **Role**: `ADMIN`, `TESTER`
- **Response (`204 No Content`)**

---

## 7. Bugs (`/api/bugs`)

### `GET /api/bugs`
- **Role**: Authenticated
- **Query Params**: `projectId`, `status` (`OPEN`, `FIXED`, `CLOSED`), `severity` (`CRITICAL`, `HIGH`, `MEDIUM`, `LOW`)
- **Response (`200 OK`)**: Array of `BugDTO`

### `GET /api/bugs/{id}`
- **Role**: Authenticated
- **Response (`200 OK`)**: `BugDTO`

### `GET /api/requirements/{reqId}/bugs`
- **Role**: Authenticated
- **Response (`200 OK`)**: Array of `BugDTO`

### `POST /api/bugs`
- **Role**: `ADMIN`, `TESTER`
- **Request**:
  ```json
  {
    "title": "Discount rounding off by 1 cent",
    "description": "Occurs on 15% promo with $19.99 subtotal",
    "severity": "MEDIUM",
    "requirementId": 2,
    "testCaseId": 3
  }
  ```
- **Response (`201 Created`)**: `BugDTO`

### `PUT /api/bugs/{id}`
- **Role**: `ADMIN`, `TESTER`
- **Request**: `BugDTO`
- **Response (`200 OK`)**: `BugDTO`

### `PATCH /api/bugs/{id}/status`
- **Role**: `ADMIN`, `TESTER`, `ANALYST`
- **Request**: `{ "status": "FIXED" }`
- **Response (`200 OK`)**: `BugDTO`

### `DELETE /api/bugs/{id}`
- **Role**: `ADMIN`, `TESTER`
- **Response (`204 No Content`)**

---

## 8. Dashboard, Matrix, Export & Audit

### `GET /api/dashboard/summary?projectId=`
- **Role**: Authenticated
- **Response (`200 OK`)**: `CoverageSummaryDTO` (KPIs, status breakdown, test results breakdown, uncovered requirements list)

### `GET /api/traceability?projectId=`
- **Role**: Authenticated
- **Response (`200 OK`)**: Array of `TraceabilityRowDTO`

### `GET /api/export/traceability.csv?projectId=`
- **Role**: Authenticated
- **Response (`200 OK`, `text/csv`)**: Downloads `reqtrace-traceability-matrix.csv`

### `GET /api/audit?entityType=`
- **Role**: Authenticated
- **Response (`200 OK`)**: Array of `AuditLog` entries ordered newest first
