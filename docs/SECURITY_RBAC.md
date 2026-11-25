# Security and authorization model

## Roles

### ADMIN
- Full read access to active student/company/drive/application data.
- Create, update and soft-delete Student and Company records.
- Approve or reject company records; students see approved companies only.
- Create recruiter accounts linked to a Company.
- Create/update drives; soft-delete drives.
- Read all applications, move them through the allowed status workflow, and inspect the status history.

### STUDENT
- Read active companies and placement drives.
- Read only the Student profile linked to the authenticated account.
- Update only the student's own display name and skills; academic and verification fields remain placement-administered.
- Submit applications for that linked profile only. The client cannot choose a `studentId`.
- Read only their own application records and status. No update or delete endpoint is available to students.

### RECRUITER
- Read only the linked Company profile and its active drives.
- Update the linked Company profile; company ownership and approval status are server-controlled.
- Create/update placement drives only for the linked Company.
- Read applications attached to that Company's drives.
- Applicant names and application details are company-scoped; student email is omitted from recruiter application responses.
- Cannot view the complete student directory, create companies/students, or change application statuses.

## Permission matrix

| Operation | ADMIN | STUDENT | RECRUITER |
|---|---:|---:|---:|
| Browse active companies | Yes | Yes | Linked company only |
| Create/update/soft-delete company | Yes | No | Linked company profile only |
| Approve/reject company | Yes | No | No |
| Browse student directory | Yes | No | No |
| Read own student profile | No | Yes | No |
| Manage student profile | Full | Own name and skills | No |
| Browse active drives | Yes | Yes | Linked company only |
| Create/update drive | Yes | No | Linked company only |
| Soft-delete drive | Yes | No | No |
| Submit application | No | Own identity only | No |
| Read applications | All | Own only | Linked company only |
| Change application status | Yes | No | No |
| Read status history | Yes | No | No |
| Create recruiter account | Yes | No | No |
| Read role-scoped dashboard | Yes | Yes | Yes |
| Global skill intelligence | Yes | No | No |

## Authentication

`POST /api/auth/login` verifies an email/password pair using BCrypt. The server issues an HMAC-SHA256 JWT. The browser stores the token in local storage for this local MVP and sends it as `Authorization: Bearer <token>`. The JWT contains the subject and expiry; each request reloads the user from the database, so disabled/soft-deleted accounts stop authenticating. Default token lifetime is 12 hours.

Configuration:
- `APP_JWT_SECRET`: at least 32 bytes; required unless the explicit `local` profile is selected.
- `APP_JWT_TTL_SECONDS`: token lifetime.
- `APP_SEED_DEMO_USERS`: defaults to `true` only in the local profile; defaults to `false` in other profiles.
- A temporary password is required when an Admin creates a student login; no shared fallback password is used.

## Soft delete

Student, Company, PlacementDrive and PlatformUser records include `deletedAt`. API queries hide archived records. Application rows and status history are retained. Soft-deleting a Student disables its linked Student account; soft-deleting a Company disables recruiter accounts linked to that company.

## Application workflow and audit history

Allowed transitions:
- `APPLIED -> SHORTLISTED | REJECTED`
- `SHORTLISTED -> INTERVIEW | REJECTED`
- `INTERVIEW -> OFFERED | REJECTED`

`OFFERED` and `REJECTED` are terminal in this MVP. Every successful status change stores previous status, new status, actor email, timestamp and optional note in `application_status_history`.

## Important production hardening

- H2 console is a development convenience; disable it outside local development.
- Use PostgreSQL with TLS, a restricted database account, and managed secrets.
- Use HTTPS, restrict CORS origins, add rate limiting, MFA for Admin, password reset, login throttling and security event monitoring.
- Consider HttpOnly secure cookies instead of browser localStorage for a public internet deployment.
- Add integration tests and restore-tested backups before real student data is stored.

The recruiter profile edit API is `PATCH /api/companies/me`; it derives company ownership from the signed-in account and does not accept an approval status.
