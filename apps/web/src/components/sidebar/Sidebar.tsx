// apps/web/src/components/sidebar/Sidebar.tsx

import { SIDEBAR_CONFIG, type SidebarRole } from './sidebar.config';
import { SidebarItem } from './SidebarItem';
import { SidebarSupportCard } from './SidebarSupportCard';

interface SidebarProps {
  currentUserRole?: SidebarRole;
}

export const Sidebar = ({
  currentUserRole = 'STUDENT',
}: SidebarProps) => {
  const visibleItems = SIDEBAR_CONFIG.filter((item) =>
    item.allowedRoles.includes(currentUserRole)
  );

  return (
    <aside className="fixed left-0 top-0 flex h-screen w-60 flex-col border-r border-border bg-surface">
      {/* Logo / Header */}
      <div className="px-5 pt-6 pb-5">
        <div className="flex items-center gap-2.5">
          <div className="flex h-9 w-9 items-center justify-center rounded-control bg-primary text-button text-white shadow-sm">
            I
          </div>

          <div className="min-w-0">
            <h1 className="text-h4 text-text-primary">IWMS</h1>
            <p className="text-caption text-text-muted">Internship Portal</p>
          </div>
        </div>
      </div>

      {/* Navigation */}
      <nav className="flex-1 px-3 pt-2">
        <div className="space-y-1">
          {visibleItems.map((item) => (
            <SidebarItem
              key={item.id}
              label={item.label}
              path={item.path}
              icon={item.icon}
            />
          ))}
        </div>
      </nav>

      {/* Footer */}
      <div className="mt-auto border-t border-border/70 px-3 py-4">
        <SidebarSupportCard />
      </div>
    </aside>
  );
};