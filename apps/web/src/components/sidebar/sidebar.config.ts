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
    | 'faq'
    | 'users'
    | 'advertisements';

export interface SidebarItemConfig {
  id: string;
  label: string;
  icon: SidebarIconKey;
  pathByRole: Partial<Record<SidebarRole, string>>;
  allowedRoles: SidebarRole[];
}

export const SIDEBAR_CONFIG: SidebarItemConfig[] = [
  {
    id: 'dashboard',
    label: 'Dashboard',
    icon: 'dashboard',
    allowedRoles: ['STUDENT', 'COORDINATOR', 'ADMIN', 'SUPERVISOR', 'TEACHING_ASSISTANT'],
    pathByRole: {
      STUDENT: '/student/dashboard',
      COORDINATOR: '/coordinator/dashboard',
      ADMIN: '/admin/dashboard',
      SUPERVISOR: '/supervisor/dashboard',
      TEACHING_ASSISTANT: '/ta/dashboard',
    },
  },
  {
    id: 'admin-user-management',
    label: 'User Management',
    icon: 'users',
    allowedRoles: ['ADMIN'],
    pathByRole: {
      ADMIN: '/admin/student-import',
    },
  },
  {
    id: 'student-import',
    label: 'Student Import',
    icon: 'users',
    allowedRoles: ['COORDINATOR'],
    pathByRole: {
      COORDINATOR: '/coordinator/student-import',
    },
  },
  {
    id: 'applications',
    label: 'Applications',
    icon: 'applications',
    allowedRoles: ['STUDENT', 'COORDINATOR', 'TEACHING_ASSISTANT'],
    pathByRole: {
      STUDENT: '/student/applications',
      COORDINATOR: '/coordinator/applications',
      TEACHING_ASSISTANT: '/ta/applications',
    },
  },
  {
    id: 'documents',
    label: 'Documents',
    icon: 'documents',
    allowedRoles: ['STUDENT', 'COORDINATOR', 'ADMIN'],
    pathByRole: {
      STUDENT: '/student/documents',
      COORDINATOR: '/coordinator/documents',
      ADMIN: '/admin/documents',
    },
  },
  {
    id: 'history',
    label: 'History',
    icon: 'history',
    allowedRoles: ['STUDENT'],
    pathByRole: {
      STUDENT: '/student/history',
    },
  },
  {
    id: 'advertisements',
    label: 'Advertisements',
    icon: 'advertisements',
    allowedRoles: ['STUDENT', 'ADMIN'],
    pathByRole: {
      STUDENT: '/student/advertisements',
      ADMIN: '/admin/advertisements',
    },
  },
  {
    id: 'faq',
    label: 'S.S.S',
    icon: 'faq',
    allowedRoles: ['STUDENT', 'COORDINATOR', 'ADMIN', 'SUPERVISOR', 'TEACHING_ASSISTANT'],
    pathByRole: {
      STUDENT: '/student/faq',
      COORDINATOR: '/coordinator/faq',
      ADMIN: '/admin/faq',
      SUPERVISOR: '/supervisor/faq',
      TEACHING_ASSISTANT: '/ta/faq',
    },
  },
];