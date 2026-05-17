import { SIDEBAR_CONFIG, type SidebarRole } from './sidebar.config';
import { SidebarItem } from './SidebarItem';
import { SidebarSupportCard } from './SidebarSupportCard';
import { useTranslation } from 'react-i18next';

interface SidebarProps {
    currentUserRole?: SidebarRole;
}

export const Sidebar = ({
                            currentUserRole = 'STUDENT',
                        }: SidebarProps) => {
    const { t } = useTranslation('common');
    const visibleItems = SIDEBAR_CONFIG.filter((item) =>
        item.allowedRoles.includes(currentUserRole)
    );

    const isStudent = currentUserRole === "STUDENT";

    return (
        <aside className="fixed left-0 top-0 flex h-screen w-60 flex-col border-r border-border bg-surface">
            <div className="px-5 pb-5 pt-6">
                <div className="flex items-center gap-2.5">
                    <div className="flex h-9 w-9 items-center justify-center rounded-control bg-primary text-button text-white shadow-sm">
                        I
                    </div>

                    <div className="min-w-0">
                        <h1 className="text-h4 text-text-primary">IWMS</h1>
                        <p className="text-caption text-text-muted">{t('sidebar.internshipPortal')}</p>
                    </div>
                </div>
            </div>

            <nav className="flex-1 px-3 pt-2">
                <div className="space-y-1">
                    {visibleItems.map((item) => {
                        const path = item.pathByRole[currentUserRole];

                        if (!path) return null;

                        return (
                            <SidebarItem
                                key={item.id}
                                label={t(`sidebar.${item.id}`, item.label)}
                                path={path}
                                icon={item.icon}
                            />
                        );
                    })}
                </div>
            </nav>

            {isStudent && (
                <div className="mt-auto border-t border-border/70 px-3 py-4">
                    <SidebarSupportCard />
                </div>
            )}
        </aside>
    );
};