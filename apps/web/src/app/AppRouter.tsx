import { Navigate, Route, Routes } from 'react-router-dom';
import { AppLayout } from '../layouts/AppLayout';
import { RoleProtectedRoute } from './RoleProtectedRoute';
import { GuestRoute } from './GuestRoute';

import { LoginPage } from '../pages/LoginPage';
import { ForgotPasswordPage } from '../pages/ForgotPasswordPage';
import { SetPasswordPage } from '../pages/SetPasswordPage';
import { TermsPage } from '../pages/TermsPage';
import { PrivacyPage } from '../pages/PrivacyPage';
import { ContactPage } from '../pages/ContactPage';
import { HelpPage } from '../pages/HelpPage';

import { StudentDashboardPage } from '../pages/dashboard/StudentDashboardPage';
import { AdvertisementsPage } from '../pages/student/AdvertisementsPage';
import { ApplicationsPage } from '../pages/student/ApplicationsPage';
import { CoordinatorDashboardPage } from '../pages/dashboard/CoordinatorDashboardPage';
import { DeadlinesPage } from '../pages/coordinator/DeadlinesPage';
import { SupervisorDashboardPage } from '../pages/dashboard/SupervisorDashboardPage';
import { AdminDashboardPage } from '../pages/dashboard/AdminDashboardPage';
import { TADashboardPage } from '../pages/dashboard/TADashboardPage';
import { AdminStudentImportPage } from '../pages/dashboard/AdminStudentImportPage';
import { CoordinatorStudentImportPage } from '../pages/dashboard/CoordinatorStudentImportPage';
import { AdminManagementPage } from '../pages/dashboard/AdminManagementPage';
import { CoordinatorManagementPage } from '../pages/dashboard/CoordinatorManagementPage';

import { StudentApplicationsLayout } from '../pages/applications/student/StudentApplicationsLayout';
import { StudentInternshipCourseSelectionPage } from '../pages/applications/student/StudentInternshipCourseSelectionPage';
import { StudentInternshipReportUploadPage } from '../pages/applications/student/StudentInternshipReportUploadPage';
import { StudentInternshipReviewPage } from '../pages/applications/student/StudentInternshipReviewPage';
import { AdminFaqListPage } from '../pages/admin/AdminFaqListPage';
import { AdminFaqNewPage } from '../pages/admin/AdminFaqNewPage';
import { AdminFaqEditPage } from '../pages/admin/AdminFaqEditPage';
import { AdminAnnouncementsPage } from '../pages/admin/AdminAnnouncementsPage';
import { AdminAnnouncementNewPage } from '../pages/admin/AdminAnnouncementNewPage';
import { AuditLogsPage } from '../pages/admin/AuditLogsPage';
import { StudentFaqPage } from '../pages/student/StudentFaqPage';
import { RegisterPage } from '../pages/RegisterPage';
import { CreateNotificationPage } from '../pages/notifications/CreateNotificationPage';
import { StudentNotificationsPage } from '../pages/notifications/StudentNotificationsPage';
import { RuleEnginePage } from '../features/rules/pages/RuleEnginePage';
import { ApplicationsListPage } from '../features/coordinator/review/pages/ApplicationsListPage';
import { ApplicationDetailPage } from '../features/coordinator/review/pages/ApplicationDetailPage';
import { SupervisorApplicationsListPage } from '../features/supervisor/evaluation/pages/SupervisorApplicationsListPage';
import { SupervisorEvaluationDetailPage } from '../features/supervisor/evaluation/pages/SupervisorEvaluationDetailPage';
import { CoordinatorStatisticsPage } from '../pages/dashboard/CoordinatorStatisticsPage';
import { CoordinatorCompanyDetailPage } from '../pages/dashboard/CoordinatorCompanyDetailPage';
import { AdminCompaniesPage } from '../pages/admin/AdminCompaniesPage';
import { ProfilePage } from '../features/profile/ProfilePage';
import { InternshipHistoryPage } from '../features/student/history/pages/InternshipHistoryPage';
import { InternshipHistoryDetailPage } from '../features/student/history/pages/InternshipHistoryDetailPage';
import { StudentSurveyPage } from '../features/survey/pages/StudentSurveyPage';
import { StudentSurveysPage } from '../features/survey/pages/StudentSurveysPage';
import { SurveyManagementPage } from '../features/survey/pages/SurveyManagementPage';
import { SurveyStatisticsPage } from '../features/survey/pages/SurveyStatisticsPage';

export function AppRouter() {
    return (
        <Routes>
            {/* Public / guest-only routes — authenticated users are redirected to their dashboard */}
            <Route element={<GuestRoute />}>
                <Route path="/login" element={<LoginPage />} />
                <Route path="/register" element={<RegisterPage />} />

            </Route>

            {/* Truly public routes (accessible regardless of auth state) */}
            <Route path="/forgot-password" element={<ForgotPasswordPage />} />
            <Route path="/set-password" element={<SetPasswordPage />} />
            <Route path="/terms" element={<TermsPage />} />
            <Route path="/privacy" element={<PrivacyPage />} />
            <Route path="/contact" element={<ContactPage />} />
            <Route path="/help" element={<HelpPage />} />

            {/* Protected dashboard routes — each guarded by role */}
            <Route element={<AppLayout />}>
                <Route
                    path="/student/dashboard"
                    element={
                        <RoleProtectedRoute allowedRoles={['STUDENT']}>
                            <StudentDashboardPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/student/notifications"
                    element={
                        <RoleProtectedRoute allowedRoles={['STUDENT']}>
                            <StudentNotificationsPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/student/advertisements"
                    element={
                        <RoleProtectedRoute allowedRoles={['STUDENT']}>
                            <AdvertisementsPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/student/application-status"
                    element={
                        <RoleProtectedRoute allowedRoles={['STUDENT']}>
                            <ApplicationsPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/student/applications"
                    element={
                        <RoleProtectedRoute allowedRoles={['STUDENT']}>
                            <StudentApplicationsLayout />
                        </RoleProtectedRoute>
                    }
                >
                    <Route index element={<StudentInternshipCourseSelectionPage />} />
                    <Route path="report-upload" element={<StudentInternshipReportUploadPage />} />
                    <Route path="review" element={<StudentInternshipReviewPage />} />
                </Route>
                <Route
                    path="/student/history"
                    element={
                        <RoleProtectedRoute allowedRoles={['STUDENT']}>
                            <InternshipHistoryPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/student/history/:id"
                    element={
                        <RoleProtectedRoute allowedRoles={['STUDENT']}>
                            <InternshipHistoryDetailPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/coordinator/dashboard"
                    element={
                        <RoleProtectedRoute allowedRoles={['COORDINATOR']}>
                            <CoordinatorDashboardPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/coordinator/notifications/create"
                    element={
                        <RoleProtectedRoute allowedRoles={['COORDINATOR']}>
                            <CreateNotificationPage role="COORDINATOR" />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/coordinator/deadlines"
                    element={
                        <RoleProtectedRoute allowedRoles={['COORDINATOR']}>
                            <DeadlinesPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/supervisor/dashboard"
                    element={
                        <RoleProtectedRoute allowedRoles={['SUPERVISOR']}>
                            <SupervisorDashboardPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/supervisor/evaluations"
                    element={
                        <RoleProtectedRoute allowedRoles={['SUPERVISOR']}>
                            <SupervisorApplicationsListPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/supervisor/evaluations/:id"
                    element={
                        <RoleProtectedRoute allowedRoles={['SUPERVISOR']}>
                            <SupervisorEvaluationDetailPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/admin/dashboard"
                    element={
                        <RoleProtectedRoute allowedRoles={['ADMIN']}>
                            <AdminDashboardPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/admin/notifications/create"
                    element={
                        <RoleProtectedRoute allowedRoles={['ADMIN']}>
                            <CreateNotificationPage role="ADMIN" />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/student/faq"
                    element={
                        <RoleProtectedRoute allowedRoles={['STUDENT']}>
                            <StudentFaqPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/admin/faq"
                    element={
                        <RoleProtectedRoute allowedRoles={['ADMIN']}>
                            <AdminFaqListPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/admin/faq/new"
                    element={
                        <RoleProtectedRoute allowedRoles={['ADMIN']}>
                            <AdminFaqNewPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/admin/faq/:id/edit"
                    element={
                        <RoleProtectedRoute allowedRoles={['ADMIN']}>
                            <AdminFaqEditPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/coordinator/faq"
                    element={
                        <RoleProtectedRoute allowedRoles={['COORDINATOR']}>
                            <StudentFaqPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/supervisor/faq"
                    element={
                        <RoleProtectedRoute allowedRoles={['SUPERVISOR']}>
                            <StudentFaqPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/ta/faq"
                    element={
                        <RoleProtectedRoute allowedRoles={['TEACHING_ASSISTANT']}>
                            <StudentFaqPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/ta/dashboard"
                    element={
                        <RoleProtectedRoute allowedRoles={['TEACHING_ASSISTANT']}>
                            <TADashboardPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/admin/student-import"
                    element={
                        <RoleProtectedRoute allowedRoles={['ADMIN']}>
                            <AdminStudentImportPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/admin/advertisements"
                    element={
                        <RoleProtectedRoute allowedRoles={['ADMIN']}>
                            <AdminAnnouncementsPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/admin/advertisements/new"
                    element={
                        <RoleProtectedRoute allowedRoles={['ADMIN']}>
                            <AdminAnnouncementNewPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/coordinator/student-import"
                    element={
                        <RoleProtectedRoute allowedRoles={['COORDINATOR']}>
                            <CoordinatorStudentImportPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/admin/rules"
                    element={
                        <RoleProtectedRoute allowedRoles={['ADMIN', 'COORDINATOR']}>
                            <RuleEnginePage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/admin/manage"
                    element={
                        <RoleProtectedRoute allowedRoles={['ADMIN']}>
                            <AdminManagementPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/admin/audit-logs"
                    element={
                        <RoleProtectedRoute allowedRoles={['ADMIN']}>
                            <AuditLogsPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/coordinator/manage"
                    element={
                        <RoleProtectedRoute allowedRoles={['COORDINATOR']}>
                            <CoordinatorManagementPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/coordinator/applications"
                    element={
                        <RoleProtectedRoute allowedRoles={['COORDINATOR', 'TEACHING_ASSISTANT']}>
                            <ApplicationsListPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/coordinator/applications/:id"
                    element={
                        <RoleProtectedRoute allowedRoles={['COORDINATOR', 'TEACHING_ASSISTANT']}>
                            <ApplicationDetailPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/coordinator/statistics"
                    element={
                        <RoleProtectedRoute allowedRoles={['COORDINATOR', 'ADMIN']}>
                            <CoordinatorStatisticsPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/admin/companies"
                    element={
                        <RoleProtectedRoute allowedRoles={['ADMIN', 'COORDINATOR']}>
                            <AdminCompaniesPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/admin/companies/:id"
                    element={
                        <RoleProtectedRoute allowedRoles={['ADMIN', 'COORDINATOR']}>
                            <CoordinatorCompanyDetailPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/coordinator/companies"
                    element={
                        <RoleProtectedRoute allowedRoles={['COORDINATOR', 'ADMIN']}>
                            <AdminCompaniesPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/coordinator/companies/:id"
                    element={
                        <RoleProtectedRoute allowedRoles={['COORDINATOR', 'ADMIN']}>
                            <CoordinatorCompanyDetailPage />
                        </RoleProtectedRoute>
                    }
                />
                {/* Survey — student fills, admin/coordinator manages */}
                <Route
                    path="/student/surveys"
                    element={
                        <RoleProtectedRoute allowedRoles={['STUDENT']}>
                            <StudentSurveysPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/student/surveys/:surveyId"
                    element={
                        <RoleProtectedRoute allowedRoles={['STUDENT']}>
                            <StudentSurveyPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/admin/surveys"
                    element={
                        <RoleProtectedRoute allowedRoles={['ADMIN', 'COORDINATOR']}>
                            <SurveyManagementPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/coordinator/surveys"
                    element={
                        <RoleProtectedRoute allowedRoles={['ADMIN', 'COORDINATOR']}>
                            <SurveyManagementPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/admin/surveys/:surveyId/statistics"
                    element={
                        <RoleProtectedRoute allowedRoles={['ADMIN', 'COORDINATOR']}>
                            <SurveyStatisticsPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/coordinator/surveys/:surveyId/statistics"
                    element={
                        <RoleProtectedRoute allowedRoles={['ADMIN', 'COORDINATOR']}>
                            <SurveyStatisticsPage />
                        </RoleProtectedRoute>
                    }
                />
                <Route
                    path="/coordinator/surveys/statistics"
                    element={
                        <RoleProtectedRoute allowedRoles={['ADMIN', 'COORDINATOR']}>
                            <Navigate to="/coordinator/surveys" replace />
                        </RoleProtectedRoute>
                    }
                />
                {/* Profile — all authenticated roles */}
                <Route
                    path="/profile"
                    element={
                        <RoleProtectedRoute allowedRoles={['STUDENT', 'COORDINATOR', 'SUPERVISOR', 'ADMIN', 'TEACHING_ASSISTANT']}>
                            <ProfilePage />
                        </RoleProtectedRoute>
                    }
                />
            </Route>

            {/* Root redirect — RoleProtectedRoute handles authenticated redirect, unauthenticated → /login */}
            <Route
                path="/"
                element={
                    <RoleProtectedRoute allowedRoles={['STUDENT', 'COORDINATOR', 'SUPERVISOR', 'ADMIN', 'TEACHING_ASSISTANT']}>
                        {/* This node is never rendered — RoleProtectedRoute will redirect to the correct dashboard */}
                        <Navigate to="/login" replace />
                    </RoleProtectedRoute>
                }
            />

            <Route path="*" element={<Navigate to="/login" replace />} />
        </Routes>
    );
}
