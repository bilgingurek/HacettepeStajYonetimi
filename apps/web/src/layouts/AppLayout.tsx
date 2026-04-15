import { Outlet } from 'react-router-dom';
import { Sidebar } from '../components/sidebar/Sidebar';
import { Topbar } from '../components/topbar/Topbar';
import type { SidebarRole } from '../components/sidebar/sidebar.config';
import { useAuth } from '../features/auth/useAuth';

const roleLabelMap: Record<SidebarRole, string> = {
    STUDENT: 'STUDENT',
    COORDINATOR: 'COORDINATOR',
    ADMIN: 'ADMINISTRATOR',
    SUPERVISOR: 'SUPERVISOR',
    TEACHING_ASSISTANT: 'TEACHING ASSISTANT',
};

export function AppLayout() {
    const { user, token, logout } = useAuth();

    const currentRole = (user?.roles?.[0] ?? 'STUDENT') as SidebarRole;

    return (
        <div className="min-h-screen bg-bg">
            <Sidebar currentUserRole={currentRole} />

            <main className="ml-60 min-h-screen bg-bg">
                <Topbar
                    useMockUser={false}
                    showLogoInsteadOfSearch={true}
                    onLogout={logout}
                    authToken={token}
                    currentRole={currentRole}
                    user={
                        user
                            ? {
                                fullName: user.displayName,
                                roleLabel: roleLabelMap[currentRole],
                                email: user.email,
                                initials: user.displayName?.charAt(0)?.toUpperCase() ?? 'U',
                            }
                            : null
                    }
                />

                <div className="px-6 py-5">
                    <Outlet />
                </div>
            </main>
        </div>
    );
}
