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
  - Files:
    - `apps/web/src/pages/applications/student/StudentApplicationsLayout.tsx`
    - `apps/web/src/pages/applications/student/StudentInternshipCourseSelectionPage.tsx`
    - `apps/web/src/pages/applications/student/StudentInternshipReportUploadPage.tsx` (placeholder)
    - `apps/web/src/pages/applications/student/StudentInternshipReviewPage.tsx` (placeholder)

