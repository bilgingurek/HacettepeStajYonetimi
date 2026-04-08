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
import { AkademisyenLoginPage } from '../pages/AkademisyenLoginPage';
import { TALoginPage } from '../pages/TALoginPage';

import { StudentDashboardPage } from '../pages/dashboard/StudentDashboardPage';
import { CoordinatorDashboardPage } from '../pages/dashboard/CoordinatorDashboardPage';
import { SupervisorDashboardPage } from '../pages/dashboard/SupervisorDashboardPage';
import { AdminDashboardPage } from '../pages/dashboard/AdminDashboardPage';
import { TADashboardPage } from '../pages/dashboard/TADashboardPage';
import { CreateNotificationPage } from '../pages/notifications/CreateNotificationPage';
import { StudentNotificationsPage } from '../pages/notifications/StudentNotificationsPage';

export function AppRouter() {
    return (
        <Routes>
            {/* Public / guest-only routes — authenticated users are redirected to their dashboard */}
            <Route element={<GuestRoute />}>
                <Route path="/login" element={<LoginPage />} />
                <Route path="/akademisyen-giris" element={<AkademisyenLoginPage />} />
                <Route path="/ta-giris" element={<TALoginPage />} />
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
                    path="/supervisor/dashboard"
                    element={
                        <RoleProtectedRoute allowedRoles={['SUPERVISOR']}>
                            <SupervisorDashboardPage />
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
                    path="/ta/dashboard"
                    element={
                        <RoleProtectedRoute allowedRoles={['TEACHING_ASSISTANT']}>
                            <TADashboardPage />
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
