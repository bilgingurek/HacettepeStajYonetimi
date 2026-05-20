import { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  AlertTriangle,
  Bell,
  CalendarClock,
  ClipboardList,
  FileText,
  GraduationCap,
  History,
  Megaphone,
  ShieldCheck,
} from 'lucide-react';
import { useAuth } from '../../features/auth/useAuth';
import { getMyApplications } from '../../services/internshipApplication';
import { getActivePeriods } from '../../services/internshipPeriod';
import { getInternshipOverview } from '../../services/internshipApplications';
import { getInternshipHistory } from '../../services/studentHistory';
import { listMyNotifications } from '../../services/notifications';
import type { InternshipApplication, InternshipStatus } from '../../types/internship';
import { DashboardBadge, MetricCard, SkeletonLine } from './_components';

type EligibilityStatus = 'ELIGIBLE' | 'NOT_ELIGIBLE' | 'BLOCKED';

const TERMINAL_STATUSES: InternshipStatus[] = ['APPROVED', 'COMPLETED', 'REJECTED', 'INVALIDATED'];

const STATUS_TONE: Record<InternshipStatus, 'success' | 'warning' | 'danger' | 'info' | 'neutral'> = {
  APPROVED: 'success',
  COMPLETED: 'success',
  REJECTED: 'danger',
  RULE_CHECK_FAILED: 'danger',
  REVISION_REQUIRED: 'warning',
  WAITING_COMPANY_CONFIRMATION: 'warning',
  WAITING_DOCUMENTS: 'warning',
  UNDER_REVIEW: 'info',
  SUBMITTED: 'info',
  DRAFT: 'neutral',
  INVALIDATED: 'neutral',
};

function formatDate(iso: string | null, locale: string) {
  if (!iso) return null;
  return new Date(iso).toLocaleDateString(locale, { day: 'numeric', month: 'short', year: 'numeric' });
}

function daysUntil(iso: string): number {
  return Math.ceil((new Date(iso).getTime() - Date.now()) / 86_400_000);
}

function isInProgress(app: InternshipApplication) {
  return !TERMINAL_STATUSES.includes(app.currentStatus);
}

export function StudentDashboardPage() {
  const { t, i18n } = useTranslation('dashboard');
  const { user, token } = useAuth();

  const locale = i18n.language?.startsWith('tr') ? 'tr-TR' : 'en-GB';
  const firstName = user?.displayName?.split(' ')[0] ?? t('studentHome.fallbackName');

  const applicationsQuery = useQuery({
    queryKey: ['student-dashboard', 'applications'],
    queryFn: getMyApplications,
  });

  const periodsQuery = useQuery({
    queryKey: ['student-dashboard', 'active-periods'],
    queryFn: getActivePeriods,
  });

  const overviewQuery = useQuery({
    queryKey: ['student-dashboard', 'overview'],
    queryFn: getInternshipOverview,
  });

  const historyQuery = useQuery({
    queryKey: ['student-dashboard', 'history'],
    queryFn: getInternshipHistory,
  });

  const notificationsQuery = useQuery({
    queryKey: ['student-dashboard', 'notifications'],
    queryFn: () => listMyNotifications(token ?? ''),
    enabled: Boolean(token),
  });

  const applications = applicationsQuery.data ?? [];
  const latestApp: InternshipApplication | null = applications[0] ?? null;
  const currentPeriod = (periodsQuery.data ?? [])[0] ?? null;
  const days = currentPeriod ? daysUntil(currentPeriod.submissionDeadline) : null;
  const eligibility = (overviewQuery.data?.mandatoryEligibilityStatus ?? null) as EligibilityStatus | null;
  const completedCoursesCount = overviewQuery.data?.completedCourses.length ?? 0;
  const pastInternshipsCount = (historyQuery.data ?? []).length;
  const unreadNotifications = useMemo(
    () => (notificationsQuery.data ?? []).filter((n) => !n.read),
    [notificationsQuery.data],
  );

  const eligibilityVariant: 'success' | 'warning' | 'danger' | 'neutral' =
    eligibility === 'ELIGIBLE'
      ? 'success'
      : eligibility === 'NOT_ELIGIBLE'
        ? 'warning'
        : eligibility === 'BLOCKED'
          ? 'danger'
          : 'neutral';

  const inProgressApp = applications.find(isInProgress) ?? null;
  const recentHistory = (historyQuery.data ?? []).slice(0, 3);
  const recentNotifications = unreadNotifications.slice(0, 3);

  return (
    <div className="mx-auto max-w-6xl space-y-6 pb-12">
      {/* Welcome strip */}
      <section className="rounded-card border border-border bg-card p-card-padding shadow-card">
        <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <h2 className="text-h2 text-text-primary">
              {t('studentHome.welcome', { name: firstName })}
            </h2>
            <p className="mt-1 text-body-sm text-text-secondary">{t('studentHome.subtitle')}</p>
          </div>
          {eligibility && (
            <DashboardBadge variant={eligibilityVariant === 'neutral' ? 'info' : eligibilityVariant}>
              <ShieldCheck size={11} />
              {t(`studentHome.eligibility.${eligibility}`)}
            </DashboardBadge>
          )}
        </div>

        {eligibility && eligibility !== 'ELIGIBLE' && (
          <div className="mt-4 flex items-start gap-3 rounded-lg border border-warning-border bg-warning-subtle px-4 py-3">
            <AlertTriangle size={16} className="mt-0.5 text-warning shrink-0" />
            <div>
              <p className="text-body-sm font-semibold text-text-primary">
                {t(`studentHome.eligibilityNotice.${eligibility}.title`)}
              </p>
              <p className="mt-0.5 text-caption text-text-secondary">
                {t(`studentHome.eligibilityNotice.${eligibility}.body`)}
              </p>
            </div>
          </div>
        )}
      </section>

      {/* Metrics row */}
      <section className="grid grid-cols-2 gap-4 lg:grid-cols-4">
        <MetricCard
          icon={<ShieldCheck size={20} />}
          label={t('studentHome.metrics.eligibility')}
          value={
            overviewQuery.isLoading
              ? t('studentHome.unknown')
              : eligibility
                ? t(`studentHome.eligibility.${eligibility}`)
                : t('studentHome.unknown')
          }
          accent={eligibilityVariant === 'neutral' ? 'primary' : eligibilityVariant === 'warning' ? 'warning' : eligibilityVariant === 'danger' ? 'danger' : 'success'}
        />
        <MetricCard
          icon={<GraduationCap size={20} />}
          label={t('studentHome.metrics.completedCourses')}
          value={overviewQuery.isLoading ? '—' : completedCoursesCount}
          accent="info"
        />
        <MetricCard
          icon={<History size={20} />}
          label={t('studentHome.metrics.pastInternships')}
          value={historyQuery.isLoading ? '—' : pastInternshipsCount}
          accent="primary"
        />
        <MetricCard
          icon={<Bell size={20} />}
          label={t('studentHome.metrics.unreadNotifications')}
          value={notificationsQuery.isLoading ? '—' : unreadNotifications.length}
          accent={unreadNotifications.length > 0 ? 'warning' : 'primary'}
          badge={
            unreadNotifications.length > 0 ? (
              <DashboardBadge variant="warning">{t('studentHome.metrics.newBadge')}</DashboardBadge>
            ) : undefined
          }
        />
      </section>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        {/* Current application */}
        <div className="rounded-card border border-border bg-card p-card-padding shadow-card lg:col-span-2">
          <div className="flex items-center justify-between">
            <h2 className="text-h3 text-text-primary">{t('student.internshipApplicationTitle')}</h2>
            <Link to="/student/application-status" className="text-caption font-medium text-primary hover:underline">
              {t('student.viewAll')}
            </Link>
          </div>

          {applicationsQuery.isLoading ? (
            <div className="mt-4 space-y-2">
              <SkeletonLine className="h-4 w-2/3" />
              <SkeletonLine className="h-3 w-1/3" />
              <SkeletonLine className="h-8 w-32" />
            </div>
          ) : inProgressApp ? (
            <div className="mt-4 space-y-3">
              <div className="flex items-start justify-between gap-3">
                <div>
                  <p className="text-body-sm font-semibold text-text-primary">
                    {inProgressApp.title ?? `${inProgressApp.internshipType} Internship`}
                  </p>
                  {inProgressApp.periodLabel && (
                    <p className="mt-0.5 text-caption text-text-muted">{inProgressApp.periodLabel}</p>
                  )}
                </div>
                <DashboardBadge variant={STATUS_TONE[inProgressApp.currentStatus]}>
                  {t(`studentHome.status.${inProgressApp.currentStatus}`)}
                </DashboardBadge>
              </div>
              <div className="grid grid-cols-2 gap-2 text-caption text-text-muted">
                <span>
                  {t('student.start')}{' '}
                  <span className="font-medium text-text-primary">
                    {formatDate(inProgressApp.startDate, locale) ?? t('studentHome.unknown')}
                  </span>
                </span>
                <span>
                  {t('student.end')}{' '}
                  <span className="font-medium text-text-primary">
                    {formatDate(inProgressApp.endDate, locale) ?? t('studentHome.unknown')}
                  </span>
                </span>
              </div>
              <Link
                to="/student/application-status"
                className="inline-flex items-center gap-1.5 rounded-control border border-border px-3 py-1.5 text-caption font-medium text-text-secondary hover:bg-surface transition-colors"
              >
                <FileText size={13} />
                {t('student.trackStatus')}
              </Link>
            </div>
          ) : latestApp ? (
            <div className="mt-4 space-y-3">
              <div className="flex items-start justify-between gap-3">
                <div>
                  <p className="text-body-sm font-semibold text-text-primary">
                    {latestApp.title ?? `${latestApp.internshipType} Internship`}
                  </p>
                  {latestApp.periodLabel && (
                    <p className="mt-0.5 text-caption text-text-muted">{latestApp.periodLabel}</p>
                  )}
                </div>
                <DashboardBadge variant={STATUS_TONE[latestApp.currentStatus]}>
                  {t(`studentHome.status.${latestApp.currentStatus}`)}
                </DashboardBadge>
              </div>
              <Link
                to="/student/applications"
                className="inline-flex items-center gap-1.5 rounded-control bg-primary px-3 py-1.5 text-caption font-semibold text-primary-fg hover:bg-primary-hover transition-colors"
              >
                <FileText size={13} />
                {t('studentHome.quickActions.apply')}
              </Link>
            </div>
          ) : (
            <div className="mt-4 space-y-3">
              <p className="text-body-sm text-text-secondary">{t('student.noApplicationDesc')}</p>
              <Link
                to="/student/applications"
                className="inline-flex items-center gap-1.5 rounded-control bg-primary px-3 py-1.5 text-caption font-semibold text-primary-fg hover:bg-primary-hover transition-colors"
              >
                <FileText size={13} />
                {t('studentHome.quickActions.apply')}
              </Link>
            </div>
          )}
        </div>

        {/* Deadline */}
        <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
          <h2 className="text-h3 text-text-primary">{t('deadlinesAlerts')}</h2>
          {periodsQuery.isLoading ? (
            <div className="mt-3 space-y-2">
              <SkeletonLine className="h-4 w-1/2" />
              <SkeletonLine className="h-3 w-2/3" />
            </div>
          ) : currentPeriod ? (
            <div className="mt-3 space-y-2">
              <p className="text-body-sm font-semibold text-text-primary">
                {currentPeriod.academicYear} {currentPeriod.semester}
              </p>
              <div className="flex items-center gap-2 text-caption text-text-muted">
                <CalendarClock size={13} />
                <span>
                  {t('student.deadlineLabel')}{' '}
                  <span className="font-medium text-text-primary">
                    {formatDate(currentPeriod.submissionDeadline, locale)}
                  </span>
                </span>
              </div>
              {days !== null && (
                <div
                  className={`flex items-center gap-1.5 rounded-lg px-2.5 py-1.5 text-caption font-medium ${
                    days < 0
                      ? 'bg-surface text-text-muted border border-border'
                      : days <= 7
                        ? 'bg-danger-subtle text-danger border border-danger-border'
                        : 'bg-warning-subtle text-warning border border-warning-border'
                  }`}
                >
                  {days >= 0 && days <= 7 && <AlertTriangle size={12} />}
                  {days < 0
                    ? t('student.deadlinePassed')
                    : days === 0
                      ? t('student.deadlineToday')
                      : t('student.daysLeft', { count: days })}
                </div>
              )}
            </div>
          ) : (
            <p className="mt-2 text-body-sm text-text-secondary">{t('deadlinesAlertsDesc')}</p>
          )}
        </div>
      </div>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        {/* Notifications preview */}
        <div className="rounded-card border border-border bg-card p-card-padding shadow-card flex flex-col">
          <div className="flex items-center justify-between">
            <h2 className="text-h3 text-text-primary flex items-center gap-2">
              <Bell size={16} className="text-primary" />
              {t('studentHome.notifications.title')}
            </h2>
            <Link to="/student/notifications" className="text-caption font-medium text-primary hover:underline">
              {t('studentHome.notifications.viewAll')}
            </Link>
          </div>

          {notificationsQuery.isLoading ? (
            <div className="mt-3 space-y-2">
              {[0, 1, 2].map((i) => (
                <SkeletonLine key={i} className="h-12 w-full" />
              ))}
            </div>
          ) : notificationsQuery.isError ? (
            <p className="mt-3 text-body-sm text-danger">{t('studentHome.notifications.error')}</p>
          ) : recentNotifications.length === 0 ? (
            <p className="mt-3 text-body-sm text-text-muted">{t('studentHome.notifications.empty')}</p>
          ) : (
            <ul className="mt-3 space-y-2">
              {recentNotifications.map((n) => (
                <li
                  key={n.id}
                  className="rounded-lg border border-border bg-surface px-3 py-2 hover:bg-card-hover transition-colors"
                >
                  <p className="text-body-sm font-medium text-text-primary line-clamp-1">{n.title}</p>
                  <p className="mt-0.5 text-caption text-text-muted line-clamp-1">{n.message}</p>
                </li>
              ))}
            </ul>
          )}
        </div>

        {/* History preview */}
        <div className="rounded-card border border-border bg-card p-card-padding shadow-card flex flex-col">
          <div className="flex items-center justify-between">
            <h2 className="text-h3 text-text-primary flex items-center gap-2">
              <History size={16} className="text-primary" />
              {t('studentHome.history.title')}
            </h2>
            <Link to="/student/history" className="text-caption font-medium text-primary hover:underline">
              {t('studentHome.history.viewAll')}
            </Link>
          </div>

          {historyQuery.isLoading ? (
            <div className="mt-3 space-y-2">
              {[0, 1, 2].map((i) => (
                <SkeletonLine key={i} className="h-12 w-full" />
              ))}
            </div>
          ) : historyQuery.isError ? (
            <p className="mt-3 text-body-sm text-danger">{t('studentHome.history.error')}</p>
          ) : recentHistory.length === 0 ? (
            <p className="mt-3 text-body-sm text-text-muted">{t('studentHome.history.empty')}</p>
          ) : (
            <ul className="mt-3 space-y-2">
              {recentHistory.map((h) => (
                <li
                  key={h.internshipId}
                  className="flex items-center justify-between gap-3 rounded-lg border border-border bg-surface px-3 py-2"
                >
                  <div className="min-w-0">
                    <p className="text-body-sm font-medium text-text-primary line-clamp-1">
                      {h.title ?? h.courseCode ?? `#${h.internshipId}`}
                    </p>
                    <p className="mt-0.5 text-caption text-text-muted">
                      {formatDate(h.startDate, locale) ?? '—'} – {formatDate(h.endDate, locale) ?? '—'}
                    </p>
                  </div>
                  <DashboardBadge variant={STATUS_TONE[h.status]}>
                    {t(`studentHome.status.${h.status}`)}
                  </DashboardBadge>
                </li>
              ))}
            </ul>
          )}
        </div>
      </div>

      {/* Quick actions */}
      <section>
        <h2 className="text-h3 text-text-primary mb-3">{t('studentHome.quickActions.title')}</h2>
        <div className="grid grid-cols-2 gap-3 md:grid-cols-4">
          <Link
            to="/student/applications"
            className="rounded-card border border-border bg-card shadow-card p-4 hover:border-primary/40 hover:shadow-md transition-all flex items-center gap-3"
          >
            <div className="w-9 h-9 rounded-xl bg-primary-subtle text-primary flex items-center justify-center shrink-0">
              <FileText size={16} />
            </div>
            <span className="text-body-sm font-semibold text-text-primary">{t('studentHome.quickActions.apply')}</span>
          </Link>
          <Link
            to="/student/history"
            className="rounded-card border border-border bg-card shadow-card p-4 hover:border-primary/40 hover:shadow-md transition-all flex items-center gap-3"
          >
            <div className="w-9 h-9 rounded-xl bg-info-subtle text-info flex items-center justify-center shrink-0">
              <ClipboardList size={16} />
            </div>
            <span className="text-body-sm font-semibold text-text-primary">{t('studentHome.quickActions.history')}</span>
          </Link>
          <Link
            to="/student/notifications"
            className="rounded-card border border-border bg-card shadow-card p-4 hover:border-primary/40 hover:shadow-md transition-all flex items-center gap-3"
          >
            <div className="w-9 h-9 rounded-xl bg-warning-subtle text-warning flex items-center justify-center shrink-0">
              <Bell size={16} />
            </div>
            <span className="text-body-sm font-semibold text-text-primary">{t('studentHome.quickActions.notifications')}</span>
          </Link>
          <Link
            to="/student/advertisements"
            className="rounded-card border border-border bg-card shadow-card p-4 hover:border-primary/40 hover:shadow-md transition-all flex items-center gap-3"
          >
            <div className="w-9 h-9 rounded-xl bg-success-subtle text-success flex items-center justify-center shrink-0">
              <Megaphone size={16} />
            </div>
            <span className="text-body-sm font-semibold text-text-primary">{t('studentHome.quickActions.advertisements')}</span>
          </Link>
        </div>
      </section>

    </div>
  );
}
