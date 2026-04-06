import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '../features/auth/useAuth';
import type { SidebarRole } from '../components/sidebar/sidebar.config';

const dashboardPathByRole: Record<SidebarRole, string> = {
    STUDENT: '/student/dashboard',
    COORDINATOR: '/coordinator/dashboard',
    ADMIN: '/admin/dashboard',
    SUPERVISOR: '/supervisor/dashboard',
    TEACHING_ASSISTANT: '/ta/dashboard',
};

/**
 * GuestRoute wraps pages that should only be visible to unauthenticated users
 * (e.g. /login, /akademisyen-giris, /ta-giris).
 *
 * If the user is already authenticated, they are immediately redirected to
 * their role-specific dashboard — preventing the awkward pattern of a logged-in
 * user ending up back on the login page after navigating or refreshing.
 */
export function GuestRoute() {
    const { user, isLoading } = useAuth();

    if (isLoading) {
        return (
            <div
                style={{
                    minHeight: '100vh',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    background: 'var(--color-bg)',
                }}
            >
                <span
                    style={{
                        display: 'inline-block',
                        width: '32px',
                        height: '32px',
                        border: '3px solid var(--color-border)',
                        borderTopColor: 'var(--color-primary)',
                        borderRadius: '50%',
                        animation: 'spin 0.7s linear infinite',
                    }}
                />
            </div>
        );
    }

    if (user) {
        const primaryRole = user.roles?.[0] as SidebarRole | undefined;
        const redirectPath = primaryRole ? dashboardPathByRole[primaryRole] : '/login';
        return <Navigate to={redirectPath} replace />;
    }

    return <Outlet />;
}
