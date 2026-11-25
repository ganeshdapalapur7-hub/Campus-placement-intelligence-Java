# Demo walkthrough — RBAC edition

1. Start the app and open `http://localhost:8080`.
2. Sign in using a demo account from `README_KANNADA.md` or `README.md`.
3. As Admin, view the seeded directory, create a student (the form creates its login), add a company, approve it, and create a recruiter login for that company.
4. As Recruiter, verify that only the linked company and its drives/applications are visible. Recruiter can create/update company drives but cannot change application stages.
5. As Student, browse companies/drives, apply to an eligible open drive, and review only your own application status. Student cannot add/edit/delete records or change a status.
6. As Admin, move applications through `APPLIED → SHORTLISTED → INTERVIEW → OFFERED`, or reject them. Status changes are written to `application_status_history`.
7. Use Admin delete buttons to soft-delete Student, Company or Drive records. Archived records are hidden from active directories while application history is retained.
8. Check `http://localhost:8080/api/health` for application/database status.

The seeded names and outcomes are fictional demonstration records. Demo passwords are development-only.
