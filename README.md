# Campus Placement & Skill Intelligence Platform

**Java-first campus recruitment platform** built with Java 21, Spring Boot, Spring Data JPA, H2/PostgreSQL and a responsive web dashboard.

> This is a Java-first MVP with authenticated ADMIN, STUDENT and RECRUITER roles, server-enforced authorization, soft-delete lifecycle, placement workflows, demo data and an explainable skill-match engine. It is not a finished production SaaS; additional production hardening is documented below.

## 1. What is included

- **Overview dashboard** — student, company, drive and application KPIs; placement funnel; latest drives.
- **Student management** — create, search, update and view student profiles with skills, CGPA and resume-readiness score.
- **Company directory** — employer profiles and sectors.
- **Placement drives** — role, package, minimum CGPA, eligible branches, required skills and deadlines.
- **Application pipeline** — students submit their own applications; only Admin can move them through Applied, Shortlisted, Interview, Offered and Rejected. Recruiters see only applications for their company (read-only).
- **Skill Intelligence** — explainable match score, missing skills and recommendations for each student/drive.
- **Persistent local database** — H2 file database by default; PostgreSQL and MySQL profiles included for Docker.
- **Security** — Spring Security, signed JWT bearer tokens, BCrypt password hashing and method-level role checks.
- **Soft delete and audit trail** — archived student/company/drive/user records retain application history; application-stage changes are recorded.
- **Health and Actuator endpoints**.
- **Modern responsive UI** — sidebar navigation, KPI cards, charts, tables, filters and modal forms; no Node.js or npm required.

## 2. Technology

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Backend | Spring Boot 3.5.16, Spring MVC |
| Persistence | Spring Data JPA, Hibernate |
| Local database | H2 file database (persistent) |
| Optional databases | PostgreSQL 16 and MySQL 8.4 using Docker Compose |
| Validation | Jakarta Bean Validation |
| Security | Spring Security, JWT, BCrypt |
| Monitoring | Spring Boot Actuator |
| Frontend | HTML5, CSS3, Vanilla JavaScript, SVG/CSS charts |
| Build | Maven |

Spring Boot 3.5.16 requires Java 17 or newer; this project targets Java 21. See the official [Spring Boot system requirements](https://docs.spring.io/spring-boot/3.5/system-requirements.html).

## 3. Requirements

Install:

1. **JDK 21** (64-bit).
2. Internet access on first start (the included launcher downloads Maven locally if it is not already installed).
3. VS Code or IntelliJ IDEA (optional, but recommended).

Check in PowerShell:

```powershell
java -version
mvn -version
```

If `mvn` is not recognized, you can still use the included `run-windows.bat`: it downloads Apache Maven 3.10.1 into the project-local `.tools/` directory. Node.js, npm and pnpm are **not required** for this Java project. Apache Maven 3.10.1 is the current recommended Maven release at the time this package was prepared; see the [official Maven download page](https://maven.apache.org/download.cgi).

## 4. Run on Windows (recommended: easiest mode)

1. Extract the ZIP completely.
2. Open the extracted `Campus-Placement-Intelligence-Java` folder in VS Code.
3. Open Terminal → New Terminal. Ensure the terminal path is the folder containing `pom.xml`.
4. Double-click `run-windows.bat`, or run:

```powershell
.\run-windows.bat
```

The launcher checks Java, downloads Maven locally if needed, selects the local profile, creates a process-local cryptographically random JWT secret when one is not supplied, and runs the application. The secret is not written to disk. Demo data and demo accounts are disabled by default. If you use Maven directly, set `APP_JWT_SECRET` yourself and select the local profile explicitly first:

```powershell
$env:SPRING_PROFILES_ACTIVE = "local"
$env:APP_JWT_SECRET = "set-a-random-secret-of-at-least-32-bytes"
mvn spring-boot:run
```

The first launch needs internet access to download Maven (if missing) and project dependencies. The app starts on **http://localhost:8080**. Open that URL in Chrome.

The local H2 database is stored under `./data/` and survives app restarts. Do not delete that folder unless you intentionally want to reset local data. No sample records or login accounts are created unless you explicitly enable their seed settings and provide the required demo credentials.

## 5. Secure local demo configuration

Demo credentials are never stored in Java source or public documentation. For a local-only demo, copy `.env.example` to `.env`, replace its placeholders with unique local values, and keep the file untracked. Set these variables before starting the app:

- `APP_JWT_SECRET` — a random value of at least 32 bytes.
- `APP_SEED_DEMO_USERS=true` and `APP_DEMO_DATA_ENABLED=true`.
- `APP_DEMO_ADMIN_EMAIL` and `APP_DEMO_ADMIN_PASSWORD`.
- `APP_DEMO_RECRUITER_EMAIL` and `APP_DEMO_RECRUITER_PASSWORD`.
- `APP_DEMO_STUDENT_PASSWORD`.

When `APP_SEED_DEMO_USERS=true`, startup fails with a configuration error if any demo credential is missing. The application never supplies an insecure password or JWT fallback. Keep `.env` outside source control and use a secret manager for shared environments.

## 6. Run with PostgreSQL (optional)

The default H2 mode does not require Docker. To use PostgreSQL instead:

1. Start Docker Desktop.
2. Copy `.env.example` to `.env` and replace all database and JWT placeholders with local values. Compose reads this file before starting PostgreSQL.
3. From the project root run:

```powershell
docker compose up -d postgres
```

4. Set the profile and environment variables for the current PowerShell session before running the application. Use values from your untracked `.env` file or a secret manager:

```powershell
$env:SPRING_PROFILES_ACTIVE = "postgres"
$env:DB_USER = "your-local-database-user"
$env:DB_PASSWORD = "your-local-database-password"
$env:APP_JWT_SECRET = "your-random-secret-of-at-least-32-bytes"
$env:APP_SEED_DEMO_USERS = "true"
$env:APP_DEMO_DATA_ENABLED = "true"
mvn spring-boot:run
```

The Compose database requires `DB_NAME`, `DB_USER`, `DB_PASSWORD` and `APP_JWT_SECRET` to be set. There are no database-password or JWT-secret fallbacks. Demo users and demo records are off unless enabled, and enabling demo users also requires all `APP_DEMO_*` credential variables. PostgreSQL data is stored in the named Docker volume `campus_pg_data`.

To stop PostgreSQL without deleting data:

```powershell
docker compose stop postgres
```

Do not use `docker compose down -v` unless you intentionally want to delete the database volume.

To start the full PostgreSQL application stack in Docker, copy `.env.example` to `.env`, replace the database password and JWT secret, and run:

```powershell
docker compose up --build -d
```

For MySQL 8.4, set `DB_NAME`, `DB_USER`, `DB_PASSWORD` and `DB_ROOT_PASSWORD` in `.env` and run:

```powershell
docker compose -f docker-compose.mysql.yml up --build -d
```

Both Compose stacks expose the application at `http://localhost:8080`. Demo users and records are disabled by default in Compose; enable the two `APP_*` seed settings only for local evaluation.

## 7. Main pages and API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/health` | Database health |
| GET | `/api/dashboard/summary` | Dashboard KPIs and funnel |
| POST | `/api/auth/login` | Public login; returns JWT |
| GET | `/api/auth/me` | Current signed-in account |
| GET | `/api/students` | Admin only: list/search students |
| POST | `/api/students` | Admin only: create student + login |
| GET | `/api/students/me` | Student only: own profile |
| PATCH | `/api/students/me` | Student only: update own name and skills |
| GET | `/api/students/{id}` | Admin only: student details |
| PUT | `/api/students/{id}` | Admin only: update student |
| DELETE | `/api/students/{id}` | Admin only: soft-delete student + disable login |
| GET | `/api/companies` | Admin/Student: active companies; Recruiter: linked company only |
| POST | `/api/companies` | Admin only: create company |
| PATCH | `/api/companies/{id}/approval` | Admin only: approve or reject a company |
| PATCH | `/api/companies/me` | Recruiter only: update its linked company profile |
| PUT | `/api/companies/{id}` | Admin only: update company |
| DELETE | `/api/companies/{id}` | Admin only: soft-delete company |
| GET | `/api/drives` | Admin/Student: active drives; Recruiter: linked company only |
| POST | `/api/drives` | Admin or linked Recruiter: create drive |
| PUT | `/api/drives/{id}` | Admin or owning Recruiter: update drive |
| DELETE | `/api/drives/{id}` | Admin only: soft-delete drive |
| GET | `/api/applications` | Admin all; Student own; Recruiter own-company read-only |
| POST | `/api/applications` | Student only; server derives student identity from JWT |
| PATCH | `/api/applications/{id}/status` | Admin only: update application status |
| GET | `/api/applications/{id}/history` | Admin only: status audit history |
| POST | `/api/admin/users/recruiters` | Admin only: provision recruiter account |
| GET | `/api/intelligence/overview` | Admin only: skill demand analysis |
| GET | `/api/intelligence/recommendations/{studentId}` | Admin only: best-fit open drives and skill gaps |
| GET | `/api/intelligence/recommendations/me` | Student only: own recommendations |
| GET | `/api/admin/reports/applications.csv` | Admin only: download a CSV application report |
| GET | `/actuator/health` | Spring Actuator health |

Example student JSON:

```json
{
  "name": "Aarav Kumar",
  "email": "aarav@example.edu",
  "branch": "CSE",
  "cgpa": 8.4,
  "graduationYear": 2027,
  "skills": ["Java", "Spring Boot", "SQL", "Git"],
  "resumeScore": 82
}
```

Example drive JSON:

```json
{
  "title": "Graduate Software Engineer",
  "companyId": 1,
  "role": "Backend Engineer",
  "packageLpa": 8.5,
  "minCgpa": 7.0,
  "eligibleBranches": ["CSE", "ISE", "ECE"],
  "requiredSkills": ["Java", "Spring Boot", "SQL", "REST API"],
  "deadline": "2027-01-15"
}
```

## 8. Skill intelligence logic

The current recommendation engine is **rule-based and explainable**, not an external AI/LLM. It calculates:

- Skills match: 65% weight.
- CGPA eligibility/performance: 25% weight.
- Branch eligibility: 10% weight (ineligible branches receive a zero total score).
- Missing skills are returned so students can act on the gap.

This is a transparent MVP baseline. It can later be upgraded with an ML model after collecting consented, high-quality placement outcomes and defining evaluation metrics.

## 9. Folder structure

```text
Campus-Placement-Intelligence-Java/
├── src/main/java/in/campusintelligence/platform/
│   ├── config/              # Seed data, application configuration
│   ├── common/              # API errors and shared helpers
│   ├── student/              # Student entity, repository, service, controller
│   ├── company/              # Company entity, repository, service, controller
│   ├── drive/                # Placement drive entity and APIs
│   ├── application/          # Application pipeline and status workflow
│   ├── dashboard/            # KPI and funnel APIs
│   ├── intelligence/         # Skill match and gap analysis
│   ├── security/             # JWT authentication, users, roles and RBAC
│   └── health/               # Database health API
├── src/main/resources/
│   ├── static/               # Web dashboard (HTML/CSS/JS)
│   ├── application.yml       # H2 default configuration
│   └── application-postgres.yml
├── docs/                     # Architecture, API and RBAC guides
├── src/test/                 # RBAC integration tests
├── data/                     # Local H2 database (created at runtime)
├── docker-compose.yml
├── run-windows.bat
└── pom.xml
```

## 10. Important development notes

- The dashboard is protected by a sign-in screen and API access is enforced by Spring Security, not only by hidden UI controls.
- Demo credentials are configured only through local environment variables. The Windows launcher selects the explicit `local` profile, generates a process-local JWT key when needed, and leaves demo seeds disabled unless you opt in. Other profiles require an explicit `APP_JWT_SECRET`; a missing or short secret stops startup. Before production: add MFA, password reset, rate limiting, managed secrets, backups, TLS, file scanning/storage, email queue and deployment monitoring.
- All demo records are fictional. Replace them with authorized data before real use.
- Student, company, placement-drive and user DELETE operations are soft deletes using `deletedAt`; application records and status history are retained.
- The company approval workflow adds a nullable `companies.approval_status` column. Existing null values remain treated as approved; newly created companies start pending. Hibernate adds the column without deleting or rewriting existing company records.

## 11. Troubleshooting

**`mvn` is not recognized** — install Maven, add Maven `bin` to PATH and reopen VS Code.

**Port 8080 is occupied** — stop the app already using it, or run:

```powershell
$env:SERVER_PORT = "8081"
$env:SPRING_PROFILES_ACTIVE = "local"
mvn spring-boot:run
```

Then open `http://localhost:8081`.

**First run fails downloading dependencies** — check internet access and retry `mvn -U spring-boot:run`.

**H2 database needs reset** — stop the app first, back up `data/`, and only then remove the H2 files if you intentionally want a fresh demo database.

## Secure role-based access control

This edition includes three roles enforced by Spring Security on the server:

- **ADMIN**: create/update/soft-delete students and companies; create recruiter logins; create/manage drives; view all applications; change application stages.
- **STUDENT**: browse companies and drives; apply using the identity attached to the JWT; view only their own applications and statuses (read-only).
- **RECRUITER**: manage drives only for the linked company; view applications belonging to that company (read-only). Recruiters cannot change application stages.

Application-stage changes are Admin-only and are recorded in `application_status_history`. Student, Company, Drive and user deletions are soft deletes (`deletedAt`) so placement history is preserved. There is no public self-registration: Admin creates student profiles/login accounts and recruiter accounts.

### Local demo accounts

The repository does not publish demo email addresses or passwords. To enable local demo accounts, set `APP_SEED_DEMO_USERS=true`, provide the five `APP_DEMO_*` variables described in [Secure local demo configuration](#5-secure-local-demo-configuration), and set a random `APP_JWT_SECRET`. Keep these values in an ignored `.env` file or a local secret manager. Set `APP_SEED_DEMO_USERS=false` and `APP_DEMO_DATA_ENABLED=false` outside local evaluation.

Detailed permissions and endpoint access are documented in `docs/SECURITY_RBAC.md` and `docs/API_REFERENCE.md`. To preserve an existing H2 database, do not delete or replace the `data/` folder.
