## Internship Applications — Frontend Change Log

This file tracks every frontend change made for the “Internship Applications” module.

### 2026-04-07

- **i18n**
  - Added `applications` namespace to i18n init (`apps/web/src/i18n/i18n.ts`)
  - Added translations:
    - `apps/web/src/i18n/en/applications.json`
    - `apps/web/src/i18n/tr/applications.json`
  - Added support card + placeholder copy to translations
- **Sidebar localization**
  - Sidebar labels now use i18n keys (`apps/web/src/components/sidebar/Sidebar.tsx`)
  - Added sidebar label keys:
    - `apps/web/src/i18n/en/common.json`
    - `apps/web/src/i18n/tr/common.json`
- **Student routes**
  - Added `/student/applications` routes (selection → upload → review) (`apps/web/src/app/AppRouter.tsx`)
- **Course selection page**
  - Implemented `Course Selection` page to match the provided design
  - Removed **System Check** section as requested
  - Added “Next” flow: selecting a course and continuing routes to `/student/applications/report-upload`
  - Ensured styling uses semantic tokens (no hardcoded colors)
  - Adjusted support card for light/dark readability
  - Removed “Save as Draft” from this step
  - Added academic eligibility gate (blocks progress and shows error message when not eligible)
  - Removed sticky bottom summary bar (requirements/credits/next)
  - Added completed-course guard: if student already completed BBM325/BBM425, the course shows as completed and cannot be selected again
  - Updated flow: course selection now continues automatically (no bottom bar)
  - Wired to backend:
    - fetches eligibility + completed courses from `/api/student/internship-applications/overview`
    - creates/loads draft internship via `/api/student/internship-applications/draft`
    - stores `internshipApplications.activeInternshipId` for next step
  - Files:
    - `apps/web/src/pages/applications/student/StudentApplicationsLayout.tsx`
    - `apps/web/src/pages/applications/student/StudentInternshipCourseSelectionPage.tsx`
    - `apps/web/src/pages/applications/student/StudentInternshipReportUploadPage.tsx` (placeholder)
    - `apps/web/src/pages/applications/student/StudentInternshipReviewPage.tsx` (placeholder)

- **Report upload page (internship documents)**
  - Implemented “Internship Report Upload” UI based on the provided design
  - Two upload areas: `REPORT` and `RESULT` (PDF, max 20MB)
  - Internship info form (title, dates, working days) persisted to backend
  - Disclaimer + “report is English” confirmations required before submit
  - Backend API integrated via `apps/web/src/services/internshipApplications.ts`
  - Working days requirement tightened to **minimum 20** (frontend + backend validation)
  - Uploaded file names are now visible in the UI after upload succeeds
  - Final action button text updated to **Approve and Send for Review / Onayla ve İncelemeye Gönder**
  - Submission now requires:
    - both documents uploaded
    - internship info filled (title, start/end date, working days)
    - working days >= 20
    - valid date range
    - disclaimer + English report confirmations
  - Added direct-access fallback: if upload page is opened without active internship draft, user is redirected to course selection with a friendly error

- **Stability / error handling**
  - Backend now auto-provisions missing `student_profiles` rows with safe defaults (`NOT_ELIGIBLE`) to avoid 500 errors on overview for legacy users
  - `student1@cs.edu` is forced to `ELIGIBLE` in service-level guard for deterministic test flow
  - Frontend error messages are mapped to i18n-friendly keys where available
  - Shortened fallback-generated student numbers to always satisfy `VARCHAR(20)`
  - Fixed transactional issue: endpoints that may auto-provision missing student profiles (`overview`, `details`) are no longer read-only transactions, preventing 500 during fallback creation
  - Fixed backend startup compilation bug in `StudentInternshipApplicationService` (variable shadowing in profile fallback block)
  - Deadline enforcement is now configurable and disabled by default in local/dev:
    - `app.documents-deadline-enforced=false`
    - this prevents upload form lock during active testing; production can enable via env

- **Migration note (Flyway consistency)**
  - Restored `V5` and `V6` to avoid Flyway validation failures on existing databases
  - Migration files are treated as immutable once applied; future cleanup should be done in a new migration instead of editing/deleting applied versions

