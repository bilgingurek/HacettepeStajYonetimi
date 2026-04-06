// apps/web/src/components/sidebar/sidebar.config.ts

export type SidebarRole =
  | 'STUDENT'
  | 'COORDINATOR'
  | 'ADMIN'
  | 'SUPERVISOR'
  | 'TEACHING_ASSISTANT';

export type SidebarIconKey =
  | 'dashboard'
  | 'applications'
  | 'documents'
  | 'history'
  | 'faq';

export interface SidebarItemConfig {
  id: string;
  label: string;
  path: string;
  icon: SidebarIconKey;
  allowedRoles: SidebarRole[];
}

export const SIDEBAR_CONFIG: SidebarItemConfig[] = [
  {
    id: 'dashboard',
    label: 'Dashboard',
    path: '/dashboard',
    icon: 'dashboard',
    allowedRoles: ['STUDENT', 'COORDINATOR', 'ADMIN', 'SUPERVISOR', 'TEACHING_ASSISTANT'],
  },
  {
    id: 'applications',
    label: 'Applications',
    path: '/applications',
    icon: 'applications',
    allowedRoles: ['STUDENT', 'COORDINATOR', 'TEACHING_ASSISTANT'],
  },
  {
    id: 'documents',
    label: 'Documents',
    path: '/documents',
    icon: 'documents',
    allowedRoles: ['STUDENT', 'COORDINATOR', 'ADMIN'],
  },
  {
    id: 'history',
    label: 'History',
    path: '/history',
    icon: 'history',
    allowedRoles: ['STUDENT'],
  },
  {
    id: 'faq',
    label: 'S.S.S',
    path: '/faq',
    icon: 'faq',
    allowedRoles: ['STUDENT', 'COORDINATOR', 'ADMIN', 'SUPERVISOR', 'TEACHING_ASSISTANT'],
  },
];