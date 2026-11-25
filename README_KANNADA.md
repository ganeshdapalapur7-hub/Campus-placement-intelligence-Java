# Campus Placement & Skill Intelligence Platform — ಕನ್ನಡ Quick Start

## ಪ್ರಾಜೆಕ್ಟ್ ಬಗ್ಗೆ
ಇದು Java-first Campus Placement Platform. Backend ಸಂಪೂರ್ಣ Java 21 + Spring Boot ನಲ್ಲಿ ಇದೆ. Frontend HTML, CSS ಮತ್ತು Vanilla JavaScript ಬಳಸಿ ಮಾಡಲಾಗಿದೆ. Node.js, npm ಅಥವಾ pnpm ಅಗತ್ಯವಿಲ್ಲ.

## ಒಳಗೊಂಡಿರುವ Modules
- Dashboard ಮತ್ತು placement analytics
- Student profiles ಮತ್ತು resume readiness
- Company directory
- Placement drives ಮತ್ತು eligibility
- Application pipeline: Applied → Shortlisted → Interview → Offered / Rejected
- Skill Intelligence: ವಿದ್ಯಾರ್ಥಿಯ skills ಮತ್ತು drive requirements ಹೋಲಿಸಿ match score ಹಾಗೂ missing skills ತೋರಿಸುತ್ತದೆ
- H2 persistent local database (default)
- PostgreSQL Docker profile (optional)

## Windows ನಲ್ಲಿ Run ಮಾಡುವ ವಿಧಾನ
1. ZIP extract ಮಾಡಿ.
2. Extract ಮಾಡಿದ `Campus-Placement-Intelligence-Java` folder ಅನ್ನು VS Code ನಲ್ಲಿ Open Folder ಮಾಡಿ.
3. JDK 21 install ಆಗಿದೆಯೇ ಪರಿಶೀಲಿಸಲು Terminal ನಲ್ಲಿ `java -version` run ಮಾಡಿ.
4. `run-windows.bat` ಅನ್ನು double-click ಮಾಡಿ. ಅಥವಾ VS Code Terminal ನಲ್ಲಿ ` .\run-windows.bat ` run ಮಾಡಿ.
5. Maven ನಿಮ್ಮ computer ನಲ್ಲಿ ಇಲ್ಲದಿದ್ದರೆ launcher ಅದನ್ನು `.tools` folder ಒಳಗೆ download ಮಾಡುತ್ತದೆ. ಮೊದಲ start ಸಮಯದಲ್ಲಿ Spring dependencies ಕೂಡ download ಆಗುತ್ತವೆ.
6. Browser ನಲ್ಲಿ `http://localhost:8080` ತೆರೆಯಿರಿ.

## API Health Check
`http://localhost:8080/api/health`

## ಮುಖ್ಯ ಸೂಚನೆಗಳು
- Default database H2 file mode. Data `data/` folder ಒಳಗೆ ಉಳಿಯುತ್ತದೆ. App ಮುಚ್ಚಿ ಮತ್ತೆ ತೆರೆದರೂ data ಉಳಿಯುತ್ತದೆ.
- Default run ಗೆ Docker/PostgreSQL ಅವಶ್ಯಕತೆ ಇಲ್ಲ.
- PostgreSQL ಬಳಸಲು README.md ಒಳಗಿನ Optional PostgreSQL ವಿಭಾಗ ಅನುಸರಿಸಿ.
- Demo data fictional. ನಿಜವಾದ ವಿದ್ಯಾರ್ಥಿಗಳ data ಬಳಸುವ ಮೊದಲು ಅನುಮತಿ ಮತ್ತು privacy ನಿಯಮಗಳನ್ನು ಪಾಲಿಸಿ.
- Skill match score ಈಗ explainable rule-based baseline; trained AI/ML model ಅಲ್ಲ.
- ಇದು secure MVP foundation. Production deployment ಮೊದಲು rate limiting, MFA, password reset, HTTPS, backups, secrets management ಮತ್ತು additional integration tests ಸೇರಿಸಿ security review ಮಾಡಬೇಕು.

## ಅಗತ್ಯ Software
- JDK 21 ಅಥವಾ newer
- Internet (ಮೊದಲ run‌ಗೆ Maven/dependencies download ಮಾಡಲು)
- VS Code (ಐಚ್ಛಿಕ, ಆದರೆ ಶಿಫಾರಸು)

---

# Secure Role-Based Access Control (RBAC)

ಈ build ನಲ್ಲಿ ಮೂರು authenticated roles ಇವೆ:

| Role | ಅನುಮತಿ |
|---|---|
| `ADMIN` | Students/Companies ಸೇರಿಸುವುದು, ಸಂಪಾದಿಸುವುದು, soft-delete; ಎಲ್ಲಾ drives/applications ನೋಡುವುದು; application status ಬದಲಾಯಿಸುವುದು; recruiter accounts ರಚಿಸುವುದು |
| `STUDENT` | Companies ಮತ್ತು active drives ನೋಡುವುದು; ತನ್ನ profile ನೋಡಿಕೊಳ್ಳುವುದು; ತನ್ನ ಹೆಸರಿನಲ್ಲಿ application submit ಮಾಡುವುದು; ತನ್ನ applications/status ಮಾತ್ರ read-only ಆಗಿ ನೋಡುವುದು |
| `RECRUITER` | ತನ್ನ ಕಂಪನಿಯ drives ರಚಿಸುವುದು/ಸಂಪಾದಿಸುವುದು; ತನ್ನ ಕಂಪನಿಯ applications ಮಾತ್ರ read-only ಆಗಿ ನೋಡುವುದು; application status ಬದಲಾಯಿಸಲು ಸಾಧ್ಯವಿಲ್ಲ |

### Local demo login accounts

Repository ನಲ್ಲಿ demo email/password values ಪ್ರಕಟಿಸಲಾಗುವುದಿಲ್ಲ. Local demo ಬೇಕಾದರೆ `.env.example` ಅನ್ನು `.env` ಆಗಿ copy ಮಾಡಿ, placeholders ಅನ್ನು local-only valuesಗಳಿಂದ ಬದಲಿಸಿ ಮತ್ತು file ಅನ್ನು commit ಮಾಡಬೇಡಿ. ಈ environment variables configure ಮಾಡಿ:

- `APP_JWT_SECRET` — ಕನಿಷ್ಠ 32 bytes ಇರುವ random secret.
- `APP_SEED_DEMO_USERS=true` ಮತ್ತು `APP_DEMO_DATA_ENABLED=true`.
- `APP_DEMO_ADMIN_EMAIL`, `APP_DEMO_ADMIN_PASSWORD`.
- `APP_DEMO_RECRUITER_EMAIL`, `APP_DEMO_RECRUITER_PASSWORD`.
- `APP_DEMO_STUDENT_PASSWORD`.

`APP_SEED_DEMO_USERS=true` ಇದ್ದಾಗ ಯಾವುದಾದರೂ demo credential ಇಲ್ಲದಿದ್ದರೆ startup configuration error ಜೊತೆ ನಿಲ್ಲುತ್ತದೆ. Unsafe password ಅಥವಾ JWT fallback ಇಲ್ಲ. Production ಅಥವಾ shared environment ನಲ್ಲಿ demo seeding ಅನ್ನು off ಇಡಿ.

### Admin ಕಾರ್ಯಗಳು

- Student ಸೇರಿಸುವಾಗ ಅದರ login account ಕೂಡ ಸೃಷ್ಟಿಯಾಗುತ್ತದೆ. Student form ನಲ್ಲಿ temporary password ನೀಡಿ.
- Company ಸೇರಿಸಿ; company page ನಿಂದ recruiter login ರಚಿಸಿ.
- Company, student ಮತ್ತು placement drive delete actions **soft delete** ಆಗಿವೆ. Row ಅನ್ನು database ನಿಂದ ತೆಗೆದುಹಾಕುವುದಿಲ್ಲ; `deletedAt` timestamp ಸೆಟ್ ಆಗುತ್ತದೆ. ಸಂಬಂಧಿತ application history ಉಳಿಯುತ್ತದೆ.
- Application status progression: `APPLIED → SHORTLISTED → INTERVIEW → OFFERED`, ಅಥವಾ ಯಾವುದೇ open stage ನಿಂದ `REJECTED`.
- ಪ್ರತಿಯೊಂದು status ಬದಲಾವಣೆಯೂ `application_status_history` table ನಲ್ಲಿ actor, ಸಮಯ ಮತ್ತು note ಜೊತೆಗೆ ದಾಖಲಾಗುತ್ತದೆ.

### Recruiter Scope

Recruiter login ಒಂದೇ Company record ಗೆ link ಆಗಿರುತ್ತದೆ. Recruiter ಆ ಕಂಪನಿಯ drives ಮಾತ್ರ ನೋಡಬಹುದು/ರಚಿಸಬಹುದು/ಸಂಪಾದಿಸಬಹುದು ಮತ್ತು ಅದೇ ಕಂಪನಿಯ applications ಮಾತ್ರ ನೋಡಬಹುದು. Recruiter application status ಬದಲಾಯಿಸಲು ಸಾಧ್ಯವಿಲ್ಲ; ಅದು Admin-only.

### Student Scope

Student request body ನಲ್ಲಿ `studentId` ಕಳುಹಿಸುವುದಿಲ್ಲ. Backend JWT-authenticated user ಗೆ link ಆಗಿರುವ Student profile ID ಅನ್ನು ಬಳಸಿ application ರಚಿಸುತ್ತದೆ. ಇದರಿಂದ Student ಮತ್ತೊಬ್ಬರ ಹೆಸರಿನಲ್ಲಿ ಅರ್ಜಿ ಸಲ್ಲಿಸಲು ಸಾಧ್ಯವಿಲ್ಲ. Student ಗೆ `/api/applications` ಮೂಲಕ ತನ್ನದೇ applications ಮಾತ್ರ ಸಿಗುತ್ತವೆ; status endpoint ಗೆ `PATCH` ಮಾಡಿದರೆ access ನಿರಾಕರಿಸಲಾಗುತ್ತದೆ.

### Security implementation

- Spring Security stateless filter chain
- HMAC-SHA256 signed JWT bearer tokens (12-hour default expiry)
- BCrypt password hashing (strength 12)
- Method-level `@PreAuthorize` checks on write and sensitive read endpoints
- Company-level data scoping for Recruiter
- Soft-delete fields for Student, Company, Drive and user accounts
- Application status history/audit records
- No public self-registration; student accounts are created by Admin with student profiles; recruiter accounts are created by Admin

### REST endpoints (summary)

| Method | Endpoint | Access |
|---|---|---|
| `POST` | `/api/auth/login` | Public login |
| `GET` | `/api/auth/me` | Any signed-in role |
| `GET/POST/PUT/DELETE` | `/api/companies` | GET all signed-in roles; writes Admin only |
| `GET/POST/PUT/DELETE` | `/api/students` | Admin only; `GET /api/students/me` Student only |
| `GET/POST/PUT/DELETE` | `/api/drives` | GET signed-in roles; write Admin/Recruiter (Recruiter company-scoped); delete Admin only |
| `GET/POST` | `/api/applications` | GET is role-scoped; POST Student only |
| `PATCH` | `/api/applications/{id}/status` | Admin only |
| `GET` | `/api/applications/{id}/history` | Admin only |
| `POST` | `/api/admin/users/recruiters` | Admin only |
| `GET/DELETE` | `/api/admin/users` | Admin only |
| `GET` | `/api/dashboard/summary` | Any signed-in role; role-scoped summary |
| `GET` | `/api/intelligence/overview` | Admin only |
| `GET` | `/api/intelligence/recommendations/me` | Student only |

### H2 Console (local diagnostics only)

H2 Console default ಆಗಿ disabled. Local debugging ಸಮಯದಲ್ಲಿ ಮಾತ್ರ `H2_CONSOLE_ENABLED=true` environment variable ನೀಡಿ restart ಮಾಡಿ. ಇದು local development convenience ಮಾತ್ರ; production ನಲ್ಲಿ enable ಮಾಡಬೇಡಿ.

### ಸುರಕ್ಷಿತ local configuration

Windows launcher local profile ಬಳಸುತ್ತದೆ. `APP_JWT_SECRET` ಇಲ್ಲದಿದ್ದರೆ launcher ಪ್ರಸ್ತುತ process ಗಾಗಿ random secret ಸೃಷ್ಟಿಸುತ್ತದೆ; ಅದನ್ನು disk ಗೆ ಬರೆಯುವುದಿಲ್ಲ. Maven ಅನ್ನು ನೇರವಾಗಿ ಓಡಿಸುವಾಗ `APP_JWT_SECRET` ಅನ್ನು ನೀವು ಸ್ವತಃ set ಮಾಡಬೇಕು. Demo accounts ಮತ್ತು demo data default ಆಗಿ disabled ಆಗಿವೆ. Local H2 database `data/` ಒಳಗೆ ಉಳಿಯುತ್ತದೆ; existing user data ಉಳಿಸಿಕೊಳ್ಳಲು ಆ folder ಅನ್ನು delete ಅಥವಾ overwrite ಮಾಡಬೇಡಿ.

### Production checklist

1. Set `APP_JWT_SECRET` to a cryptographically random secret of at least 32 bytes.
2. Set `APP_SEED_DEMO_USERS=false` and `APP_DEMO_DATA_ENABLED=false` for production.
3. Change all demo passwords; create a dedicated admin account through a controlled provisioning process.
4. Disable the H2 console and use PostgreSQL with TLS and a least-privilege database user.
5. Configure HTTPS, allowed CORS origins, backups, rate limiting, password reset, MFA for Admin, and security monitoring.
6. Review privacy/retention rules before storing real student data.

For the detailed route matrix, see `docs/SECURITY_RBAC.md` and `docs/API_REFERENCE.md`.


## Existing project/database ಉಳಿಸಿಕೊಂಡು RBAC build update ಮಾಡುವ ವಿಧಾನ

1. Spring Boot app ಅನ್ನು `Ctrl+C` ಮೂಲಕ ನಿಲ್ಲಿಸಿ.
2. ನಿಮ್ಮ ಪ್ರಸ್ತುತ project‌ನ `data/` folder ಅನ್ನು backup ಮಾಡಿ. ವಿಶೇಷವಾಗಿ `data/campusdb.mv.db` ಇದ್ದರೆ ಅದನ್ನು ಸುರಕ್ಷಿತವಾಗಿ ಬೇರೆಡೆ copy ಮಾಡಿ.
3. ಈ ZIP ಅನ್ನು temporary folder ಗೆ extract ಮಾಡಿ.
4. ಹಳೆಯ project ಅನ್ನು ಉಳಿಸಬೇಕಾದರೆ ZIP ಒಳಗಿನ project files ಅನ್ನು ನಿಮ್ಮ existing project folder ಗೆ merge/overwrite ಮಾಡಿ; ನಿಮ್ಮ `data/` folder ಮತ್ತು local DB ಫೈಲ್ ಅನ್ನು delete ಅಥವಾ overwrite ಮಾಡಬೇಡಿ.
5. ಹೊಸ folder ನಲ್ಲಿ run ಮಾಡುತ್ತಿದ್ದರೆ, ಹಳೆಯ project‌ನ `data/campusdb.mv.db` ಅನ್ನು ಹೊಸ project‌ನ `data/` folder ಗೆ copy ಮಾಡಿ (app ನಿಲ್ಲಿಸಿರುವಾಗ ಮಾತ್ರ).
6. ಹೊಸ code startup ಸಮಯದಲ್ಲಿ Hibernate `ddl-auto=update` ಮೂಲಕ security tables/columns ಸೇರಿಸುತ್ತದೆ; database reset ಅಗತ್ಯವಿಲ್ಲ. Demo accounts ಬೇಕಾದರೆ ಮಾತ್ರ `APP_SEED_DEMO_USERS=true` ಮಾಡಿ, ಎಲ್ಲಾ `APP_DEMO_*` credentials ನೀಡಿ.
7. `.\run-windows.bat` ಮೂಲಕ app start ಮಾಡಿ. Browser ನಲ್ಲಿ `http://localhost:8080` ತೆರೆಯಿರಿ.

ವಿಸ್ತೃತ upgrade notes: `PATCH_NOTES_KANNADA.md`.
