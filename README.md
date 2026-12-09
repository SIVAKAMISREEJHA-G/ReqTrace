<div align="center">

# 🔗 ReqTrace

### Requirements Traceability & Test Coverage Tool

*Know which requirements are tested, which are missed, and which have bugs. All in one place.*

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![JavaScript](https://img.shields.io/badge/JavaScript-Vanilla-F7DF1E?logo=javascript&logoColor=black)
![Chart.js](https://img.shields.io/badge/Chart.js-Charts-FF6384?logo=chartdotjs&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-blue)

</div>

---

## 📌 What is ReqTrace?

In every software project, the client gives **requirements** (what the software must do). Teams then write tests and fix bugs, but often lose track of what has been tested and what was missed. That usually happens in messy Excel sheets.

**ReqTrace fixes this.** It connects everything in one chain:

```
📝 Requirement  ➜  🧪 Test Cases  ➜  🐞 Bugs
```

and shows it on a dashboard, for example: **"18 of 20 requirements tested, 2 uncovered."**

---

## ✨ Features

| | Feature | Description |
|---|---|---|
| 🔐 | **Role-based login** | Admin, Analyst and Tester roles with BCrypt password hashing |
| 📁 | **Projects** | Group requirements by project |
| 📝 | **Requirements** | Auto IDs (REQ-001), priority, and status workflow |
| 🕓 | **Version history** | Every edit is saved, so nothing is lost |
| 💬 | **Clarifications** | Raise and answer doubts on a requirement |
| 🧪 | **Test cases** | Link tests to requirements and mark Pass / Fail |
| 🐞 | **Bug tracking** | Report bugs linked to tests and requirements |
| 🧮 | **Traceability matrix** | Colour-coded table: Requirement → Tests → Bugs |
| 📊 | **Coverage dashboard** | KPI cards and charts powered by live SQL data |
| 📤 | **CSV export** | Download the traceability matrix |
| 🧾 | **Audit log** | Records who changed what, and when |
| 🔎 | **Search & filter** | By status, priority and keyword |

---

## 🧠 Smart Business Rules

- ✅ **Coverage %** = requirements with at least one linked test ÷ total requirements
- 🔴 A requirement is **FAILING** if any linked test fails or it has an open bug
- 🚫 A requirement **cannot be marked VERIFIED** unless all its tests PASS and it has no open bugs
- 🕓 Every edit **automatically creates a new version**

**Status workflow:** `DRAFT → UNDER_REVIEW → APPROVED → IMPLEMENTED → VERIFIED`

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| 🖥️ Frontend | HTML5, CSS3, Vanilla JavaScript, Chart.js |
| ⚙️ Backend | Java 17, Spring Boot 3, Spring Web, Spring Data JPA, Spring Security |
| 🗄️ Database | MySQL 8 (H2 for the dev profile) |
| 🧪 Testing | JUnit 5, Mockito |
| 📦 Build | Maven |

---

## 🏗️ Architecture

```
Browser (HTML/CSS/JS)
        │  fetch() REST calls
        ▼
  Controller  →  Service  →  Repository  →  MySQL
   (APIs)      (business     (JPA)
                 logic)
```

---

## 🗃️ ER Diagram

```mermaid
erDiagram
    USERS ||--o{ REQUIREMENTS : creates
    PROJECTS ||--o{ REQUIREMENTS : contains
    REQUIREMENTS ||--o{ REQUIREMENT_VERSIONS : has
    REQUIREMENTS ||--o{ CLARIFICATIONS : has
    REQUIREMENTS }o--o{ TEST_CASES : "linked via requirement_test_map"
    TEST_CASES ||--o{ BUGS : finds
    USERS ||--o{ AUDIT_LOG : performs
```

---

## 📸 Screenshots

| Dashboard | Traceability Matrix |
|---|---|
| ![Dashboard](docs/screenshots/dashboard.png) | ![Matrix](docs/screenshots/matrix.png) |

| Requirements | Requirement Detail |
|---|---|
| ![Requirements](docs/screenshots/requirements.png) | ![Detail](docs/screenshots/detail.png) |

---

## 🚀 Quick Start

```bash
git clone https://github.com/YOUR_USERNAME/ReqTrace.git
cd ReqTrace
```

**Run with MySQL (Windows PowerShell):**
```powershell
$env:DB_PASSWORD="your_mysql_password"
mvn spring-boot:run
```

**Run without MySQL (H2):**
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Open 👉 **http://localhost:8080**

📖 Full setup guide: [HOW_TO_RUN.md](HOW_TO_RUN.md)

---

## 🔑 Demo Logins

| Role | Username | Password |
|---|---|---|
| 👑 Admin | `admin` | `Admin@123` |
| 📝 Analyst | `analyst` | `Analyst@123` |
| 🧪 Tester | `tester` | `Tester@123` |

---

## 🧪 Run Tests

```bash
mvn test
```

---

## 📂 Project Structure

```
ReqTrace/
├── database/        → schema.sql, data.sql
├── docs/            → API.md, ARCHITECTURE.md, LLD.md, screenshots
├── src/main/java/   → controller, service, repository, model, dto
├── src/main/resources/static/  → HTML, CSS, JS
└── src/test/java/   → JUnit tests
```

---

## 🔮 Future Improvements

- 📎 File attachments on requirements
- 📧 Email notifications for clarifications
- 📄 PDF report export
- 🔗 Jira / GitHub Issues integration

---

## 👩‍💻 Author

**SIVAKAMI SREEJHA G**
🔗 [GitHub](https://github.com/SIVAKAMISREEJHA-G) • 💼 [LinkedIn](https://www.linkedin.com/in/sivakami-sreejha-g-b19b17290/)

⭐ If you like this project, give it a star!
