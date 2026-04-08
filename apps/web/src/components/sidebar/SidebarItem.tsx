// apps/web/src/components/sidebar/SidebarItem.tsx

import { NavLink } from 'react-router-dom';
import {
  LayoutDashboard,
  BellRing,
  FileText,
  FolderOpen,
  History,
  HelpCircle,
} from 'lucide-react';
import type { SidebarIconKey } from './sidebar.config';

interface SidebarItemProps {
  label: string;
  path: string;
  icon: SidebarIconKey;
}

const iconMap = {
  dashboard: LayoutDashboard,
  notifications: BellRing,
  applications: FileText,
  documents: FolderOpen,
  history: History,
  faq: HelpCircle,
};

export const SidebarItem = ({ label, path, icon }: SidebarItemProps) => {
  const Icon = iconMap[icon];

  return (
    <NavLink
      to={path}
      className={({ isActive }) =>
        [
          'group flex items-center gap-3 rounded-control px-3 py-2.5 transition-colors',
          isActive
            ? 'bg-primary-subtle text-primary font-medium'
            : 'text-text-secondary hover:bg-card hover:text-text-primary',
        ].join(' ')
      }
    >
      <Icon
        size={18}
        strokeWidth={2}
        className="shrink-0"
      />

      <span
        className={[
          'text-body-sm',
          'transition-colors',
        ].join(' ')}
      >
        {label}
      </span>
    </NavLink>
  );
};
