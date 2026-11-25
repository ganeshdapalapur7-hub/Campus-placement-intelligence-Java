# CampusOS RBAC Update — ಕನ್ನಡ Patch Notes

ಈ build ಹಿಂದಿನ Campus-Placement-Intelligence-Java project‌ನ folder structure ಮತ್ತು H2 file database ವಿಧಾನವನ್ನು ಉಳಿಸಿಕೊಂಡು Spring Security/JWT role enforcement ಸೇರಿಸುತ್ತದೆ.

## Roles

- **ADMIN** — Student/Company create, update, soft-delete; recruiter account create/disable; ಎಲ್ಲಾ drives/applications; application status transition; status history; skill intelligence.
- **STUDENT** — active companies/drives browse; ತನ್ನ linked profile ಮಾತ್ರ read; ತನ್ನ ಹೆಸರಿನಲ್ಲಿ application submit; ತನ್ನ applications/status ಮಾತ್ರ read-only.
- **RECRUITER** — ತನ್ನ linked company ಮಾತ್ರ; ತನ್ನ ಕಂಪನಿಯ drives create/update; ತನ್ನ ಕಂಪನಿಯ applications read-only. Student directory, company administration, application status edit ಅಥವಾ delete ಇಲ್ಲ.

## ಮುಖ್ಯ security ನಿಯಮಗಳು

- JWT `Authorization: Bearer` token ಮೂಲಕ authentication.
- BCrypt password hashing.
- Student application request ನಲ್ಲಿ `studentId` ಸ್ವೀಕರಿಸುವುದಿಲ್ಲ; server authenticated account ನ linked Student profile ಬಳಸುತ್ತದೆ.
- Recruiter queries company scope ಮೂಲಕ filter ಆಗುತ್ತವೆ.
- `@PreAuthorize` ಮೂಲಕ sensitive backend endpoints ರಕ್ಷಿಸಲಾಗಿದೆ. UI button ಮರೆಮಾಡುವುದಷ್ಟೇ authorization ಅಲ್ಲ.
- Student, Company, Drive ಮತ್ತು PlatformUser ಗಳಲ್ಲಿ `deletedAt` soft-delete. PlacementApplication ಮತ್ತು status history hard-delete ಆಗುವುದಿಲ್ಲ.
- Status flow: `APPLIED -> SHORTLISTED -> INTERVIEW -> OFFERED`; `APPLIED`, `SHORTLISTED` ಅಥವಾ `INTERVIEW` ಹಂತದಿಂದ `REJECTED` ಆಗಬಹುದು. `OFFERED` ಮತ್ತು `REJECTED` terminal.

## Existing H2 database ಉಳಿಸುವುದು

1. App ನಿಲ್ಲಿಸಿ (`Ctrl+C`).
2. `data/` folder ಸಂಪೂರ್ಣ backup ಮಾಡಿ; ಸಾಮಾನ್ಯ H2 file `data/campusdb.mv.db`.
3. ZIP extract ಮಾಡಿ. Existing folder update ಮಾಡುವಾಗ source/config files ಮಾತ್ರ merge/overwrite ಮಾಡಿ; `data/` folder ಅನ್ನು delete/replace ಮಾಡಬೇಡಿ.
4. ಹೊಸ folder ಬಳಸುವಾಗ app ನಿಲ್ಲಿಸಿರುವಾಗ ಮಾತ್ರ ಹಳೆಯ `data/campusdb.mv.db` ಅನ್ನು ಹೊಸ folder‌ನ `data/` ಗೆ copy ಮಾಡಿ.
5. Hibernate `ddl-auto=update` security schema ಸೇರಿಸುತ್ತದೆ. Database reset ಅಥವಾ `docker compose down -v` ಅಗತ್ಯವಿಲ್ಲ.
6. `run-windows.bat` run ಮಾಡಿ. Startup ನಂತರ `http://localhost:8080` ತೆರೆಯಿರಿ.

## Local demo accounts

Repository ನಲ್ಲಿ demo credentials ಪ್ರಕಟಿಸಲಾಗುವುದಿಲ್ಲ. Local evaluationಗೆ `APP_SEED_DEMO_USERS=true` ಮಾಡಿ, `APP_DEMO_ADMIN_EMAIL`, `APP_DEMO_ADMIN_PASSWORD`, `APP_DEMO_RECRUITER_EMAIL`, `APP_DEMO_RECRUITER_PASSWORD` ಮತ್ತು `APP_DEMO_STUDENT_PASSWORD` ಅನ್ನು local environment ಅಥವಾ ignored `.env` file ಮೂಲಕ configure ಮಾಡಿ. `APP_JWT_SECRET` ಕನಿಷ್ಠ 32 bytes random value ಆಗಿರಬೇಕು. ಯಾವುದೇ credential missing ಇದ್ದರೆ startup ನಿಲ್ಲುತ್ತದೆ; fallback ಇಲ್ಲ. Production/shared environments ನಲ್ಲಿ `APP_SEED_DEMO_USERS=false` ಮತ್ತು `APP_DEMO_DATA_ENABLED=false` ಬಳಸಿ.

## Verification status

- `app.js` syntax check, XML/JSON/YAML/HTML structural checks ಮತ್ತು source-level checks ಮಾಡಲಾಗಿದೆ.
- Existing Maven test suite: 15 tests, 0 failures, 0 errors.
- In-memory H2 startup smoke check: `/actuator/health` returned HTTP 200.
- Missing `APP_JWT_SECRET` and missing demo credentials were both rejected at startup without printing secret values.
