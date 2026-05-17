import { Link, useLocation } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useQuery } from '@tanstack/react-query';
import { ChevronRight } from 'lucide-react';
import { getCompany } from '../../features/company/api';
import { getSurveyDetail } from '../../features/survey/services/surveyApi';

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
    '/coordinator/surveys': 'breadcrumb.surveys',
    '/coordinator/surveys/statistics': 'breadcrumb.surveyStatistics',

    '/admin/dashboard': 'breadcrumb.dashboard',
    '/admin/student-import': 'breadcrumb.studentImport',
    '/admin/manage': 'breadcrumb.management',
    '/admin/notifications/create': 'breadcrumb.createNotification',
    '/admin/faq': 'breadcrumb.faq',
    '/admin/faq/new': 'breadcrumb.faqNew',
    '/admin/advertisements': 'breadcrumb.advertisements',
    '/admin/advertisements/new': 'breadcrumb.advertisementNew',
    '/admin/companies': 'breadcrumb.companies',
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

interface BreadcrumbLocationState {
    breadcrumbLabel?: string;
    companyName?: string;
    surveyTitle?: string;
}

function getRoleRoot(pathname: string): string | null {
    for (const prefix of Object.keys(ROLE_ROOT_LABEL_MAP)) {
        if (pathname.startsWith(prefix + '/') || pathname === prefix) {
            return prefix;
        }
    }
    return null;
}

function getCompanyDetailId(pathname: string): number | null {
    const match = pathname.match(/^\/(?:admin|coordinator)\/companies\/(\d+)$/);
    return match ? Number(match[1]) : null;
}

interface SurveyBreadcrumbInfo {
    basePath: string;
    surveyId: number;
    statistics: boolean;
}

function getSurveyBreadcrumbInfo(pathname: string, search: string): SurveyBreadcrumbInfo | null {
    const statisticsMatch = pathname.match(/^\/(admin|coordinator)\/surveys\/\d+\/statistics$/);
    if (statisticsMatch) {
        const surveyIdMatch = pathname.match(/\/surveys\/(\d+)\/statistics$/);
        if (!surveyIdMatch) return null;

        return {
            basePath: `/${statisticsMatch[1]}/surveys`,
            surveyId: Number(surveyIdMatch[1]),
            statistics: true,
        };
    }

    const managementMatch = pathname.match(/^\/(admin|coordinator)\/surveys$/);
    if (!managementMatch) return null;

    const parsedSurveyId = Number(new URLSearchParams(search).get('surveyId'));
    if (!Number.isFinite(parsedSurveyId) || parsedSurveyId <= 0) return null;

    return {
        basePath: `/${managementMatch[1]}/surveys`,
        surveyId: parsedSurveyId,
        statistics: false,
    };
}

export function AppBreadcrumb({ items }: AppBreadcrumbProps) {
    const { t } = useTranslation('common');
    const location = useLocation();
    const state = location.state as BreadcrumbLocationState | null;
    const companyDetailId = getCompanyDetailId(location.pathname);
    const surveyBreadcrumbInfo = getSurveyBreadcrumbInfo(location.pathname, location.search);

    const { data: breadcrumbCompany } = useQuery({
        queryKey: ['company', companyDetailId],
        queryFn: () => getCompany(companyDetailId!),
        enabled: !!companyDetailId && !state?.breadcrumbLabel && !state?.companyName,
        staleTime: 60_000,
    });

    const companyDetailLabel = state?.breadcrumbLabel
        ?? state?.companyName
        ?? breadcrumbCompany?.name
        ?? t('breadcrumb.detail');

    const { data: breadcrumbSurvey } = useQuery({
        queryKey: ['admin-survey-detail', surveyBreadcrumbInfo?.surveyId],
        queryFn: () => getSurveyDetail(surveyBreadcrumbInfo!.surveyId),
        enabled: !!surveyBreadcrumbInfo && !state?.breadcrumbLabel && !state?.surveyTitle,
        staleTime: 60_000,
    });

    const surveyDetailLabel = state?.breadcrumbLabel
        ?? state?.surveyTitle
        ?? breadcrumbSurvey?.title
        ?? t('breadcrumb.detail');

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

        if (surveyBreadcrumbInfo) {
            result.push({ label: t('breadcrumb.surveys'), to: surveyBreadcrumbInfo.basePath });
            result.push(
                surveyBreadcrumbInfo.statistics
                    ? {
                        label: surveyDetailLabel,
                        to: `${surveyBreadcrumbInfo.basePath}?surveyId=${surveyBreadcrumbInfo.surveyId}`,
                    }
                    : { label: surveyDetailLabel },
            );
            if (surveyBreadcrumbInfo.statistics) {
                result.push({ label: t('breadcrumb.surveyStatistics') });
            }
        } else if (labelKey) {
            result.push({ label: t(labelKey) });
        } else {
            // For dynamic paths like /coordinator/applications/123 or /coordinator/companies/:id
            for (const [route, key] of Object.entries(ROUTE_LABEL_MAP)) {
                if (path.startsWith(route + '/')) {
                    result.push({ label: t(key), to: route });
                    result.push({
                        label: route.endsWith('/companies') ? companyDetailLabel : t('breadcrumb.detail'),
                    });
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

