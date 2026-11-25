# API reference (RBAC edition)

Base URL: `http://localhost:8080/api`

Except for login and health, requests require `Authorization: Bearer <accessToken>`.

## Auth

### Login
`POST /auth/login`
```json
{"email":"<configured-admin-email>","password":"<configured-admin-password>"}
```
Returns `accessToken`, `tokenType`, `expiresInSeconds`, and the signed-in user (`id`, `email`, `fullName`, `role`, optional `studentId`/`companyId`).

### Current user
`GET /auth/me` — any authenticated role.

## Companies
- `PATCH /companies/me` -- Recruiter only; updates the company linked to the authenticated account. Company ID and approval state are server-controlled.
- `GET /companies` — Admin sees active companies; Student sees approved companies; Recruiter sees only its linked company.
- `POST /companies` — Admin only.
- `PATCH /companies/{id}/approval` — Admin only; body is `{"status":"APPROVED"}` or `{"status":"REJECTED"}`. New companies start as `PENDING`.
- `PUT /companies/{id}` — Admin only.
- `DELETE /companies/{id}` — Admin only; soft delete and disable its recruiter accounts.

Create body:
```json
{"name":"Acme Systems","industry":"Software","location":"Bengaluru","website":"https://example.com","description":"Product engineering"}
```

## Students
- `GET /students?search=` — Admin only.
- `GET /students/{id}` — Admin only.
- `GET /students/me` — Student only; own profile.
- `PATCH /students/me` — Student only; update own `name` and `skills`. Academic and verification fields remain placement-administered.
- `POST /students` — Admin only; creates a Student record and linked Student login.
- `PUT /students/{id}` — Admin only.
- `DELETE /students/{id}` — Admin only; soft delete and disable its login.

Create body includes `initialPassword` (10–72 characters) and the student profile fields.

## Drives
- `GET /drives` — Admin/Student see active drives; Recruiter sees drives for its linked company.
- `POST /drives` — Admin or Recruiter (Recruiter must use its linked `companyId`).
- `PUT /drives/{id}` — Admin or owning Recruiter.
- `DELETE /drives/{id}` — Admin only; soft delete.

Create/update body:
```json
{
  "title":"Graduate Software Engineer",
  "companyId":1,
  "role":"Backend Engineer",
  "packageLpa":8.5,
  "minCgpa":7.0,
  "eligibleBranches":["CSE","ISE"],
  "requiredSkills":["Java","Spring Boot","SQL"],
  "deadline":"2027-02-15",
  "description":"Build APIs and services"
}
```

## Applications
- `GET /applications` — Admin sees all; Student sees own; Recruiter sees its company applications.
- `POST /applications` — Student only. Body is `{"driveId":1}`. Student ID is derived from the JWT-linked profile.
- `PATCH /applications/{id}/status` — Admin only. Body: `{"status":"SHORTLISTED","note":"Meets role requirements"}`.
- `GET /applications/{id}/history` — Admin only.

Allowed statuses: `APPLIED`, `SHORTLISTED`, `INTERVIEW`, `OFFERED`, `REJECTED`. Allowed workflow is enforced by the service; no student/recruiter write path exists.

## Admin user management
- `GET /admin/users` — Admin only.
- `POST /admin/users/recruiters` — Admin only; requires `fullName`, `email`, `password`, `companyId`.
- `DELETE /admin/users/{id}` — Admin only; soft-disable a non-admin account.

## Dashboard and intelligence
- `GET /dashboard/summary` — any authenticated role; counts are scoped to the current role.
- `GET /intelligence/overview` — Admin only.
- `GET /intelligence/recommendations/{studentId}` — Admin only.
- `GET /intelligence/recommendations/me` — Student only.

## Reports

- `GET /admin/reports/applications.csv` — Admin only; downloads application history as CSV. Spreadsheet formula prefixes are escaped, and student email is not included.

## Expected authorization behavior
- No/invalid token: `401 Unauthorized`.
- Valid token, insufficient role/scope: `403 Forbidden`.
- Missing active resource: `404 Not Found`.
- Invalid field or workflow transition: `400 Bad Request`.
