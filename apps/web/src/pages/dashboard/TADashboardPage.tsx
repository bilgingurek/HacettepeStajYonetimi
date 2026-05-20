import { useTranslation } from 'react-i18next';
import { Link, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  AlertTriangle,
  CalendarClock,
  ChevronRight,
  ClipboardList,
  Clock,
  FileWarning,
  Inbox,
} from 'lucide-react';
import { useAuth } from '../../features/auth/useAuth';
import { listApplications, type InternshipStatus } from '../../services/coordinatorReview';
import { getActivePeriods } from '../../services/internshipPeriod';
import { DashboardBadge, MetricCard, SkeletonLine, type DashboardBadgeVariant } from './_components';

const QUEUE_STATUSES: InternshipStatus[] = ['SUBMITTED', 'UNDER_REVIEW', 'REVISION_REQUIRED'];

const STATUS_TONE: Record<InternshipStatus, DashboardBadgeVariant> = {
  SUBMITTED: 'info',
  UNDER_REVIEW: 'info',
  REVISION_REQUIRED: 'warning',
  WAITING_COMPANY_CONFIRMATION: 'warning',
  WAITING_DOCUMENTS: 'warning',
  RULE_CHECK_FAILED: 'danger',
  APPROVED: 'success',
  COMPLETED: 'success',
  REJECTED: 'danger',
  INVALIDATED: 'neutral',
  DRAFT: 'neutral',
};

function daysUntil(iso: string): number {
  return Math.ceil((new Date(iso).getTime() - Date.now()) / 86_400_000);
}

function formatDate(iso: string, locale: string) {
  return new Date(iso).toLocaleDateString(locale, { day: 'numeric', month: 'short', year: 'numeric' });
}

export function TADashboardPage() {
  const { t, i18n } = useTranslation('dashboard');
  const navigate = useNavigate();
  const { user } = useAuth();
  const locale = i18n.language?.startsWith('tr') ? 'tr-TR' : 'en-GB';
  const firstName = user?.displayName?.split(' ')[0] ?? t('ta.fallbackName');

  const queueQuery = useQuery({
    queryKey: ['ta-dashboard', 'queue'],
    queryFn: () => listApplications({ page: 0, size: 5, status: QUEUE_STATUSES }),
  });

  const submittedQuery = useQuery({
    queryKey: ['ta-dashboard', 'count', 'SUBMITTED'],
    queryFn: () => listApplications({ page: 0, size: 1, status: ['SUBMITTED'] }),
  });
  const underReviewQuery = useQuery({
    queryKey: ['ta-dashboard', 'count', 'UNDER_REVIEW'],
    queryFn: () => listApplications({ page: 0, size: 1, status: ['UNDER_REVIEW'] }),
  });
  const revisionQuery = useQuery({
    queryKey: ['ta-dashboard', 'count', 'REVISION_REQUIRED'],
    queryFn: () => listApplications({ page: 0, size: 1, status: ['REVISION_REQUIRED'] }),
  });

  const periodsQuery = useQuery({
    queryKey: ['ta-dashboard', 'active-periods'],
    queryFn: getActivePeriods,
  });

  const submittedCount = submittedQuery.data?.totalElements ?? 0;
  const underReviewCount = underReviewQuery.data?.totalElements ?? 0;
  const revisionCount = revisionQuery.data?.totalElements ?? 0;
  const pendingTotal = submittedCount + underReviewCount + revisionCount;

  const countsLoading = submittedQuery.isLoading || underReviewQuery.isLoading || revisionQuery.isLoading;

  const currentPeriod = (periodsQuery.data ?? [])[0] ?? null;
  const days = currentPeriod ? daysUntil(currentPeriod.submissionDeadline) : null;

  const queueRows = queueQuery.data?.content ?? [];

  return (
    <div className="mx-auto max-w-6xl space-y-6 pb-12">
      {/* Welcome strip */}
      <section className="rounded-card border border-border bg-card p-card-padding shadow-card">
        <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <h2 className="text-h2 text-text-primary">{t('ta.welcome', { name: firstName })}</h2>
            <p className="mt-1 text-body-sm text-text-secondary">{t('ta.subtitle')}</p>
          </div>
          <button
            type="button"
            onClick={() => navigate('/coordinator/applications')}
            className="inline-flex items-center gap-2 rounded-control bg-primary px-4 py-2 text-body-sm font-semibold text-primary-fg hover:bg-primary-hover transition-colors"
          >
            <ClipboardList size={15} />
            {t('ta.reviewApplicationsBtn')}
          </button>
        </div>
      </section>

      {/* Metrics row */}
      <section className="grid grid-cols-2 gap-4 lg:grid-cols-4">
        <MetricCard
          icon={<Inbox size={20} />}
          label={t('ta.metrics.submitted')}
          value={countsLoading ? '—' : submittedCount}
          accent="info"
        />
        <MetricCard
          icon={<Clock size={20} />}
          label={t('ta.metrics.underReview')}
          value={countsLoading ? '—' : underReviewCount}
          accent="primary"
        />
        <MetricCard
          icon={<FileWarning size={20} />}
          label={t('ta.metrics.revisionRequired')}
          value={countsLoading ? '—' : revisionCount}
          accent="warning"
        />
        <MetricCard
          icon={<ClipboardList size={20} />}
          label={t('ta.metrics.totalPending')}
          value={countsLoading ? '—' : pendingTotal}
          accent={pendingTotal > 0 ? 'warning' : 'success'}
          badge={
            pendingTotal > 0 ? (
              <DashboardBadge variant="warning">!</DashboardBadge>
            ) : (
              <DashboardBadge variant="success">✓</DashboardBadge>
            )
          }
        />
      </section>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        {/* Review queue */}
        <div className="rounded-card border border-border bg-card p-card-padding shadow-card lg:col-span-2">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-h3 text-text-primary flex items-center gap-2">
                <ClipboardList size={16} className="text-primary" />
                {t('ta.queue.title')}
              </h2>
              <p className="mt-0.5 text-caption text-text-muted">{t('ta.queue.subtitle')}</p>
            </div>
            <Link to="/coordinator/applications" className="text-caption font-medium text-primary hover:underline">
              {t('ta.queue.viewAll')}
            </Link>
          </div>

          {queueQuery.isLoading ? (
            <div className="mt-4 space-y-2">
              {[0, 1, 2, 3, 4].map((i) => (
                <SkeletonLine key={i} className="h-12 w-full" />
              ))}
            </div>
          ) : queueQuery.isError ? (
            <p className="mt-4 text-body-sm text-danger">{t('ta.queue.error')}</p>
          ) : queueRows.length === 0 ? (
            <p className="mt-4 text-body-sm text-text-muted">{t('ta.queue.empty')}</p>
          ) : (
            <ul className="mt-4 divide-y divide-border rounded-lg border border-border overflow-hidden">
              {queueRows.map((row) => (
                <li key={row.internshipId}>
                  <button
                    type="button"
                    onClick={() => navigate(`/coordinator/applications/${row.internshipId}`)}
                    className="w-full flex items-center gap-3 bg-surface hover:bg-card-hover px-4 py-3 text-left transition-colors"
                  >
                    <div className="min-w-0 flex-1">
                      <p className="text-body-sm font-medium text-text-primary line-clamp-1">
                        {row.studentName}
                      </p>
                      <p className="mt-0.5 text-caption text-text-muted line-clamp-1">
                        {row.studentNumber} · {row.courseCode ?? '—'} · {formatDate(row.submittedAt, locale)}
                      </p>
                    </div>
                    <DashboardBadge variant={STATUS_TONE[row.status]}>
                      {t(`studentHome.status.${row.status}`)}
                    </DashboardBadge>
                    <ChevronRight size={14} className="text-text-muted shrink-0" />
                  </button>
                </li>
              ))}
            </ul>
          )}
        </div>

        {/* Active period */}
        <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
          <h2 className="text-h3 text-text-primary flex items-center gap-2">
            <CalendarClock size={16} className="text-primary" />
            {t('ta.period.title')}
          </h2>

          {periodsQuery.isLoading ? (
            <div className="mt-3 space-y-2">
              <SkeletonLine className="h-4 w-1/2" />
              <SkeletonLine className="h-3 w-2/3" />
            </div>
          ) : currentPeriod ? (
            <div className="mt-3 space-y-3">
              <p className="text-body-sm font-semibold text-text-primary">
                {currentPeriod.academicYear} {currentPeriod.semester}
              </p>
              <div className="flex items-center gap-2 text-caption text-text-muted">
                <CalendarClock size={13} />
                <span>
                  {t('ta.period.deadlineLabel')}{' '}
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
                    ? t('ta.deadlinePassed')
                    : days === 0
                      ? t('ta.deadlineToday')
                      : t('ta.daysUntilDeadline', { count: days })}
                </div>
              )}
            </div>
          ) : (
            <p className="mt-2 text-body-sm text-text-secondary">{t('ta.period.noActivePeriod')}</p>
          )}
        </div>
      </div>
    </div>
  );
}
