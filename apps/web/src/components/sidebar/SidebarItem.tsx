// apps/web/src/components/sidebar/SidebarItem.tsx

import { NavLink } from 'react-router-dom';
import {
  LayoutDashboard,
  BellRing,
  FileText,
  FolderOpen,
  History,
  HelpCircle,
  Megaphone,
  Users,
  ShieldCheck,
  BarChart2,
  Building2,
  CalendarClock,
  ClipboardList,
  Terminal,
} from 'lucide-react';
import type { LucideIcon } from 'lucide-react';
import type { SidebarIconKey } from './sidebar.config';

interface SidebarItemProps {
  label: string;
  path: string;
  icon: SidebarIconKey;
}

const iconMap: Record<SidebarIconKey, LucideIcon> = {
  dashboard: LayoutDashboard,
  notifications: BellRing,
  applications: FileText,
  documents: FolderOpen,
  history: History,
  faq: HelpCircle,
  advertisements: Megaphone,
  users: Users,
  management: ShieldCheck,
  statistics: BarChart2,
  companies: Building2,
  deadlines: CalendarClock,
  applicationStatus: ClipboardList,
  terminal: Terminal,
  survey: ClipboardList,
};

export const SidebarItem = ({ label, path, icon }: SidebarItemProps) => {
  const Icon = iconMap[icon];

  return (
    <NavLink
      to={path}
      className={({ isActive }) =>
        [
          'group flex items-center gap-3 rounded-control px-3 py-2.5 transition-colors relative',
          isActive
            ? 'bg-primary-subtle text-primary font-medium before:absolute before:left-0 before:top-1/2 before:-translate-y-1/2 before:h-5 before:w-0.5 before:rounded-full before:bg-primary'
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
