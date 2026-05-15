export type SidebarRole =
    | 'STUDENT'
    | 'COORDINATOR'
    | 'ADMIN'
    | 'SUPERVISOR'
    | 'TEACHING_ASSISTANT';

export type SidebarIconKey =
    | 'dashboard'
    | 'notifications'
    | 'applications'
    | 'documents'
    | 'history'
    | 'faq'
    | 'users'
    | 'advertisements'
    | 'management'
    | 'statistics'
    | 'companies'
    | 'deadlines'
    | 'applicationStatus'
    | 'terminal'
    | 'survey';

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
    id: 'student-notifications',
    label: 'Notifications',
    icon: 'notifications',
    allowedRoles: ['STUDENT'],
    pathByRole: {
      STUDENT: '/student/notifications',
    },
  },
  {
    id: 'notifications',
    label: 'Create Notification',
    icon: 'notifications',
    allowedRoles: ['COORDINATOR', 'ADMIN'],
    pathByRole: {
      COORDINATOR: '/coordinator/notifications/create',
      ADMIN: '/admin/notifications/create',
    },
  },
  {
    id: 'management',
    label: 'Management',
    icon: 'management',
    allowedRoles: ['ADMIN', 'COORDINATOR'],
    pathByRole: {
      ADMIN: '/admin/manage',
      COORDINATOR: '/coordinator/manage',
    },
  },
  {
    id: 'statistics',
    label: 'Statistics & Reports',
    icon: 'statistics',
    allowedRoles: ['COORDINATOR', 'ADMIN'],
    pathByRole: {
      COORDINATOR: '/coordinator/statistics',
      ADMIN: '/coordinator/statistics',
    },
  },
  {
    id: 'companies',
    label: 'Şirketler',
    icon: 'companies',
    allowedRoles: ['COORDINATOR', 'ADMIN'],
    pathByRole: {
      COORDINATOR: '/coordinator/companies',
      ADMIN: '/coordinator/companies',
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
    id: 'application-status',
    label: 'Application status',
    icon: 'applicationStatus',
    allowedRoles: ['STUDENT'],
    pathByRole: {
      STUDENT: '/student/application-status',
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
    id: 'student-surveys',
    label: 'Surveys',
    icon: 'survey',
    allowedRoles: ['STUDENT'],
    pathByRole: {
      STUDENT: '/student/surveys',
    },
  },
  {
    id: 'survey-manage',
    label: 'Surveys',
    icon: 'survey',
    allowedRoles: ['ADMIN', 'COORDINATOR'],
    pathByRole: {
      ADMIN: '/admin/surveys',
      COORDINATOR: '/admin/surveys',
    },
  },
  {
    id: 'survey-statistics',
    label: 'Survey Statistics',
    icon: 'statistics',
    allowedRoles: ['ADMIN', 'COORDINATOR'],
    pathByRole: {
      ADMIN: '/coordinator/surveys/statistics',
      COORDINATOR: '/coordinator/surveys/statistics',
    },
  },
  {
    id: 'deadlines',
    label: 'Deadlines',
    icon: 'deadlines',
    allowedRoles: ['COORDINATOR'],
    pathByRole: {
      COORDINATOR: '/coordinator/deadlines',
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
  {
    id: 'audit-logs',
    label: 'Audit Logs',
    icon: 'terminal',
    allowedRoles: ['ADMIN'],
    pathByRole: {
      ADMIN: '/admin/audit-logs',
    },
  },
];
