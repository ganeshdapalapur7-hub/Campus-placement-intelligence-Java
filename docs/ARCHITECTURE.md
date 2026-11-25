# Architecture Notes

## Runtime architecture

```text
Browser (HTML/CSS/Vanilla JS)
          |
          | same-origin JSON REST calls (/api/**)
          v
Spring Boot 3.5.16 (Java 21)
  |-- Dashboard API
  |-- Student API
  |-- Company API
  |-- Placement Drive API
  |-- Application workflow API
  |-- Skill Intelligence API
  |-- Health API
          |
          v
Spring Data JPA / Hibernate
          |
          +---- H2 file database (default)
          |
          +---- PostgreSQL 16 (optional profile)
          +---- MySQL 8.4 (optional profile)
```

## Domain relationships

- One company can publish many placement drives.
- Companies have an approval state; students and recruiters only receive drives from approved companies.
- One student can submit many applications.
- One drive can receive many applications.
- A unique student + drive constraint prevents duplicate applications.
- Student profile skills and drive requirements are stored as comma-separated strings for MVP simplicity. A future normalized design should use `Skill`, `StudentSkill` and `DriveSkill` tables.

## Suggested next enterprise upgrades

1. MFA, password reset, account lockout and login rate limiting.
2. Normalized skill taxonomy and proficiency levels.
3. Resume upload through S3/MinIO with file validation and malware scanning.
4. Background jobs and notification queue (Redis/RabbitMQ/Kafka).
5. Model training pipeline with explainability, evaluation, consent and bias review.
6. Additional audit events, pagination, API versioning, CI/CD and observability.

## Security architecture

```text
Browser
  | POST /api/auth/login
  v
AuthService -- BCrypt verify --> PlatformUserRepository
  | HMAC-SHA256 JWT
  v
Browser stores token and sends Authorization: Bearer ...
  |
  v
JwtAuthenticationFilter -> UserDetailsService -> current PlatformUser/Role
  |
  v
Spring Security URL protection + @PreAuthorize role checks
  |
  +-- ADMIN: global placement administration
  +-- STUDENT: own profile/applications only
  +-- RECRUITER: linked company drives/applications only
```

`PlatformUser` is the authentication identity. It can link to one `Student` profile or one `Company` for a `RECRUITER`. `ADMIN` is not publicly registerable. Application creation derives the Student identity from the authenticated principal, never from a client-supplied student identifier.

`ApplicationStatusHistory` persists admin status changes. `deletedAt` provides soft delete for Student, Company, PlacementDrive and PlatformUser records.
