import { Link, useLocation } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { ChevronRight } from 'lucide-react';

export interface BreadcrumbItem {
    label: string;
    to?: string;
}

interface AppBreadcrumbProps {
    /** Override auto-generated items with custom ones */
    items?: BreadcrumbItem[];
}

/**
 * Route → breadcrumb label key (in 'common' namespace under 'breadcrumb.*').
 * Segments that need dynamic labels (e.g. /:id) are handled by the parent
 * passing custom `items`.
 */
const ROUTE_LABEL_MAP: Record<string, string> = {
    '/student/dashboard': 'breadcrumb.dashboard',
    '/student/notifications': 'breadcrumb.notifications',
    '/student/advertisements': 'breadcrumb.advertisements',
    '/student/application-status': 'breadcrumb.applicationStatus',
    '/student/applications': 'breadcrumb.applications',
    '/student/history': 'breadcrumb.history',
    '/student/faq': 'breadcrumb.faq',
    '/student/surveys': 'breadcrumb.surveys',

    '/coordinator/dashboard': 'breadcrumb.dashboard',
    '/coordinator/applications': 'breadcrumb.applications',
    '/coordinator/notifications/create': 'breadcrumb.createNotification',
    '/coordinator/deadlines': 'breadcrumb.deadlines',
    '/coordinator/student-import': 'breadcrumb.studentImport',
    '/coordinator/manage': 'breadcrumb.management',
    '/coordinator/statistics': 'breadcrumb.statistics',
    '/coordinator/companies': 'breadcrumb.companies',
    '/coordinator/surveys/statistics': 'breadcrumb.surveyStatistics',

    '/admin/dashboard': 'breadcrumb.dashboard',
    '/admin/student-import': 'breadcrumb.studentImport',
    '/admin/manage': 'breadcrumb.management',
    '/admin/notifications/create': 'breadcrumb.createNotification',
    '/admin/faq': 'breadcrumb.faq',
    '/admin/faq/new': 'breadcrumb.faqNew',
    '/admin/advertisements': 'breadcrumb.advertisements',
    '/admin/advertisements/new': 'breadcrumb.advertisementNew',
    '/admin/surveys': 'breadcrumb.surveys',
    '/admin/rules': 'breadcrumb.ruleEngine',

    '/supervisor/dashboard': 'breadcrumb.dashboard',
    '/ta/dashboard': 'breadcrumb.dashboard',

    '/profile': 'breadcrumb.profile',
};

/**
 * Role root labels used as the first breadcrumb segment.
 */
const ROLE_ROOT_LABEL_MAP: Record<string, string> = {
    '/student': 'breadcrumb.student',
    '/coordinator': 'breadcrumb.coordinator',
    '/admin': 'breadcrumb.admin',
    '/supervisor': 'breadcrumb.supervisor',
    '/ta': 'breadcrumb.ta',
};

function getRoleRoot(pathname: string): string | null {
    for (const prefix of Object.keys(ROLE_ROOT_LABEL_MAP)) {
        if (pathname.startsWith(prefix + '/') || pathname === prefix) {
            return prefix;
        }
    }
    return null;
}

export function AppBreadcrumb({ items }: AppBreadcrumbProps) {
    const { t } = useTranslation('common');
    const location = useLocation();

    const resolved: BreadcrumbItem[] = items ?? (() => {
        const path = location.pathname;
        const result: BreadcrumbItem[] = [];

        const roleRoot = getRoleRoot(path);
        if (roleRoot) {
            const roleKey = ROLE_ROOT_LABEL_MAP[roleRoot];
            if (roleKey) {
                result.push({ label: t(roleKey) });
            }
        }

        const labelKey = ROUTE_LABEL_MAP[path];
        if (labelKey) {
            result.push({ label: t(labelKey) });
        } else {
            // For dynamic paths like /coordinator/applications/123 or /coordinator/companies/:id
            for (const [route, key] of Object.entries(ROUTE_LABEL_MAP)) {
                if (path.startsWith(route + '/')) {
                    result.push({ label: t(key), to: route });
                    // Add a generic "Detail" segment
                    result.push({ label: t('breadcrumb.detail') });
                    break;
                }
            }
        }

        return result;
    })();

    if (resolved.length === 0) return null;

    return (
        <nav aria-label="Breadcrumb" className="flex items-center gap-1 text-caption text-text-muted mb-4">
            {resolved.map((item, idx) => {
                const isLast = idx === resolved.length - 1;
                return (
                    <span key={idx} className="flex items-center gap-1">
                        {idx > 0 && <ChevronRight size={12} className="text-text-muted/60 flex-shrink-0" />}
                        {isLast || !item.to ? (
                            <span className={isLast ? 'text-text-primary font-medium' : 'text-text-muted'}>
                                {item.label}
                            </span>
                        ) : (
                            <Link
                                to={item.to}
                                className="text-text-muted hover:text-text-primary transition-colors"
                            >
                                {item.label}
                            </Link>
                        )}
                    </span>
                );
            })}
        </nav>
    );
}

