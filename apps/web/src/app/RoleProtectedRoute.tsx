import { Navigate, useLocation } from 'react-router-dom';
import type { ReactNode } from 'react';
import type { SidebarRole } from '../components/sidebar/sidebar.config';
import { useAuth } from '../features/auth/useAuth';

interface RoleProtectedRouteProps {
    allowedRoles: SidebarRole[];
    children: ReactNode;
}

const dashboardPathByRole: Record<SidebarRole, string> = {
    STUDENT: '/student/dashboard',
    COORDINATOR: '/coordinator/dashboard',
    ADMIN: '/admin/dashboard',
    SUPERVISOR: '/supervisor/dashboard',
    TEACHING_ASSISTANT: '/ta/dashboard',
};

export function RoleProtectedRoute({
                                       allowedRoles,
                                       children,
                                   }: RoleProtectedRouteProps) {
    const location = useLocation();
    const {user, isLoading } = useAuth();

    if (isLoading) {
        return (
            <div className="flex min-h-screen items-center justify-center bg-bg text-text-secondary">
                Loading...
            </div>
        );
    }

    if (!user) {
        return <Navigate to="/login" replace state={{ from: location }} />;
    }

    const primaryRole = user.roles?.[0] as SidebarRole | undefined;

    if (!primaryRole) {
        return <Navigate to="/login" replace />;
    }

    if (!allowedRoles.includes(primaryRole)) {
        return <Navigate to={dashboardPathByRole[primaryRole]} replace />;
    }

    return <>{children}</>;
}