# How to Run ReqTrace

## 1. Prerequisites
- **Java 17+** (verify: `java -version`)
- **Maven 3.8+** (verify: `mvn -version`)
- **MySQL 8** (optional — the `dev` profile runs with H2 in-memory database without MySQL)
- **Git** and a modern browser (Chrome, Edge, Firefox)

## 2. Clone the Repository
```bash
git clone https://github.com/<your-username>/reqtrace.git
cd reqtrace
```

## 3. Option A: Quick Run (H2 Dev Profile — No MySQL Required)
Spring Boot automatically loads `src/main/resources/schema.sql` and `src/main/resources/data.sql` into H2 (in MySQL compatibility mode):
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
Wait for `Started ReqTraceApplication` in the console, then open `http://localhost:8080`.

*(Optional)* H2 Console is available at `http://localhost:8080/h2-console` using JDBC URL `jdbc:h2:mem:reqtrace_db`, user `sa`, and blank password.

## 4. Option B: Run with MySQL 8
1. *(Optional)* Create the MySQL database (or let ReqTrace auto-create `reqtrace_db`):
   ```sql
   CREATE DATABASE IF NOT EXISTS reqtrace_db;
   ```
2. Set your MySQL password via environment variable (PowerShell) **or** edit `src/main/resources/application.properties`:
   ```powershell
   $env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
   mvn spring-boot:run
   ```
   Or edit `src/main/resources/application.properties` directly:
   ```properties
   spring.datasource.username=${DB_USERNAME:root}
   spring.datasource.password=${DB_PASSWORD:YOUR_MYSQL_PASSWORD}
   ```
   `schema.sql` and `data.sql` run automatically on startup (you can also load `database/schema.sql` and `database/data.sql` manually via MySQL CLI if preferred).

## 5. Open the Application
Navigate to **http://localhost:8080** (redirects to `/dashboard.html` or `/login.html`).

## 6. Default Logins (Sample Seed Data)
| Role | Username | Password | Capabilities |
|---|---|---|---|
| **ADMIN** | `admin` | `Admin@123` | Manage users/roles, view everything, full project/QA access |
| **ANALYST** | `analyst` | `Analyst@123` | Create/edit requirements, transition statuses, answer clarifications, link tests |
| **TESTER** | `tester` | `Tester@123` | Create/edit test cases, update test results (`PASS`/`FAIL`/`NOT_RUN`), report bugs |

## 7. Run Automated Tests (JUnit 5 + Mockito + MockMvc)
```bash
mvn test
```

## 8. Build Runnable JAR
```bash
mvn clean package
java -jar target/reqtrace-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
```

## 9. Troubleshooting
| Problem | Resolution |
|---|---|
| Port `8080` already in use | Start with `-Dspring-boot.run.arguments="--server.port=9090"` or set `server.port=9090` |
| Access denied for MySQL user | Verify `spring.datasource.username` and `spring.datasource.password` |
| Unknown database `reqtrace_db` | Run `CREATE DATABASE reqtrace_db;` in MySQL first |
| Wrong Java version | Install JDK 17+ and ensure `JAVA_HOME` points to it |
| `401 Unauthorized` on API calls | Sign in via `/login.html` or `POST /api/auth/login` first |
