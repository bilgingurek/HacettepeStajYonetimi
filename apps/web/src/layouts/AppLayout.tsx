import { Outlet } from 'react-router-dom';
import { Sidebar } from '../components/sidebar/Sidebar';
import { Topbar } from '../components/topbar/Topbar';
import { AppBreadcrumb } from '../components/navigation/AppBreadcrumb';
import type { SidebarRole } from '../components/sidebar/sidebar.config';
import { useAuth } from '../features/auth/useAuth';
import { useTranslation } from 'react-i18next';

const ROLE_LABEL_KEYS: Record<SidebarRole, string> = {
    STUDENT: 'roles.student',
    COORDINATOR: 'roles.coordinator',
    ADMIN: 'roles.admin',
    SUPERVISOR: 'roles.supervisor',
    TEACHING_ASSISTANT: 'roles.teachingAssistant',
};

export function AppLayout() {
    const { user, token, logout } = useAuth();
    const { t } = useTranslation('common');

    const currentRole = (user?.roles?.[0] ?? 'STUDENT') as SidebarRole;

    const roleLabel = t(ROLE_LABEL_KEYS[currentRole], { defaultValue: currentRole });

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
                                roleLabel,
                                email: user.email,
                                initials: user.displayName?.charAt(0)?.toUpperCase() ?? 'U',
                            }
                            : null
                    }
                />

                <div className="px-6 py-5">
                    <AppBreadcrumb />
                    <Outlet />
                </div>
            </main>
        </div>
    );
}
