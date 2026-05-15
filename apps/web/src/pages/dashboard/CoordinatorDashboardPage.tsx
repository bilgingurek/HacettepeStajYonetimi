import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Link, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  BarChart2,
  Building2,
  Bell,
  AlertTriangle,
  Clock,
  Shield,
  ChevronRight,
  Users,
  CalendarClock,
  CalendarDays,
  CheckCircle2,
} from 'lucide-react';
import { useAuth } from '../../features/auth/useAuth';
import { getInternshipStatistics } from '../../features/statistics/api';
import { getActivePeriods } from '../../services/internshipPeriod';
import type { InternshipPeriod } from '../../types/internship';

type BadgeVariant = 'success' | 'warning' | 'danger';

function Badge({ label, variant }: { label: string; variant: BadgeVariant }) {
  const cls: Record<BadgeVariant, string> = {
    success: 'bg-success-subtle text-success border border-success-border',
    warning: 'bg-warning-subtle text-warning border border-warning-border',
    danger: 'bg-danger-subtle text-danger border border-danger-border',
  };
  return (
    <span
      className={`inline-block text-[10px] font-bold uppercase tracking-widest px-2 py-0.5 rounded-full ${cls[variant]}`}
    >
      {label}
    </span>
  );
}

function MetricCard({
  icon,
  label,
  value,
  badge,
  iconBg,
}: {
  icon: React.ReactNode;
  label: string;
  value: string | number;
  badge?: React.ReactNode;
  iconBg: string;
}) {
  return (
    <div className="rounded-card bg-card border border-border shadow-card p-5 flex items-center gap-4">
      <div className={`w-11 h-11 rounded-xl flex items-center justify-center flex-shrink-0 ${iconBg}`}>
        {icon}
      </div>
      <div className="flex-1 min-w-0">
        <p className="text-caption text-text-muted uppercase tracking-wide mb-0.5">{label}</p>
        <div className="flex items-end gap-2">
          <p className="text-2xl font-bold text-text-primary leading-none">{value}</p>
          {badge}
        </div>
      </div>
    </div>
  );
}

function formatDeadlineDate(iso: string) {
  return new Date(iso).toLocaleDateString('en-GB', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  });
}

function daysUntilDeadline(iso: string): number {
  return Math.ceil((new Date(iso).getTime() - Date.now()) / 86_400_000);
}

export function CoordinatorDashboardPage() {
  const { t } = useTranslation('dashboard');
  const navigate = useNavigate();
  const { user } = useAuth();
  const [activePeriods, setActivePeriods] = useState<InternshipPeriod[]>([]);

  useEffect(() => {
    getActivePeriods().then(setActivePeriods).catch(() => {});
  }, []);

  const currentPeriod = activePeriods[0] ?? null;
  const daysLeft = currentPeriod ? daysUntilDeadline(currentPeriod.submissionDeadline) : null;

  const { data, isLoading } = useQuery({
    queryKey: ['coordinator-dashboard-stats'],
    queryFn: () => getInternshipStatistics({}),
  });

  const statusMap = Object.fromEntries((data?.statusBreakdown ?? []).map((s) => [s.status, s.count]));
  const underReviewCount = statusMap['UNDER_REVIEW'] ?? 0;
  const submittedCount = statusMap['SUBMITTED'] ?? 0;
  const revisionCount = statusMap['REVISION_REQUIRED'] ?? 0;
  const pendingTotal = underReviewCount + submittedCount + revisionCount;

  const pendingRows = [
    { label: t('coordinator.underReview'), count: underReviewCount, color: 'bg-warning' },
    { label: t('coordinator.submitted'), count: submittedCount, color: 'bg-primary' },
    { label: t('coordinator.revisionRequired'), count: revisionCount, color: 'bg-danger' },
  ].filter((r) => r.count > 0);

  return (
    <div className="mx-auto max-w-6xl space-y-6 pb-16">
      {/* Header */}
      <header>
        <h1 className="text-h1 text-text-primary">{t('coordinator.title')}</h1>
        {user?.email && <p className="mt-1 text-body-sm text-text-secondary">{user.email}</p>}
      </header>

      {/* Submission period strip */}
      <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
        <div className="flex flex-col gap-4 lg:flex-row lg:items-start lg:justify-between">
          <div>
            <h2 className="text-h3 text-text-primary flex items-center gap-2">
              <CalendarClock size={20} className="text-primary" />
              Submission deadlines
            </h2>
            <p className="mt-1 text-body-sm text-text-secondary">
              Active internship periods and submission windows for students.
            </p>
          </div>
          <Link
            to="/coordinator/deadlines"
            className="inline-flex shrink-0 items-center gap-1.5 rounded-control border border-border px-4 py-2 text-body-sm font-semibold text-primary hover:bg-surface transition-colors"
          >
            Manage →
          </Link>
        </div>

        {currentPeriod ? (
          <div className="mt-4 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between rounded-lg bg-surface border border-border px-4 py-3">
            <div className="flex flex-wrap items-center gap-2">
              <span className="inline-flex items-center gap-1 rounded-full bg-green-50 px-2 py-0.5 text-xs font-medium text-green-700">
                <CheckCircle2 size={11} />
                Active
              </span>
              <span className="text-sm font-medium text-text-primary">
                {currentPeriod.academicYear} {currentPeriod.semester}
              </span>
            </div>
            <div className="flex flex-wrap gap-4 text-xs text-text-muted">
              <span className="inline-flex items-center gap-1.5">
                <CalendarDays size={13} />
                Opens:{' '}
                <span className="font-medium text-text-primary">
                  {formatDeadlineDate(currentPeriod.submissionStartDate)}
                </span>
              </span>
              <span className="inline-flex items-center gap-1.5">
                <CalendarClock size={13} />
                Deadline:{' '}
                <span className="font-medium text-text-primary">
                  {formatDeadlineDate(currentPeriod.submissionDeadline)}
                </span>
              </span>
            </div>
            {daysLeft !== null && (
              <div
                className={`sm:ml-auto flex items-center gap-2 rounded-lg px-3 py-1.5 text-xs font-medium ${
                  daysLeft < 0
                    ? 'bg-slate-100 text-slate-500'
                    : daysLeft <= 7
                      ? 'bg-red-50 text-red-700'
                      : 'bg-amber-50 text-amber-700'
                }`}
              >
                {daysLeft <= 7 && daysLeft >= 0 && <AlertTriangle size={13} />}
                {daysLeft < 0
                  ? 'Deadline has passed'
                  : daysLeft === 0
                    ? 'Deadline is today!'
                    : `${daysLeft} days until deadline`}
              </div>
            )}
          </div>
        ) : (
          <p className="mt-4 text-body-sm text-text-secondary">
            No active period. Define an internship period to open submissions for students.
          </p>
        )}
      </div>

      {/* Metric cards */}
      <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">
        <MetricCard
          icon={<Users size={20} className="text-primary" />}
          iconBg="bg-primary-subtle"
          label={t('coordinator.totalInternships')}
          value={isLoading ? '—' : (data?.total ?? 0)}
        />
        <MetricCard
          icon={<Clock size={20} className="text-warning" />}
          iconBg="bg-warning-subtle"
          label={t('coordinator.pendingReview')}
          value={isLoading ? '—' : pendingTotal}
          badge={pendingTotal > 0 ? <Badge label="!" variant="warning" /> : undefined}
        />
        <MetricCard
          icon={<AlertTriangle size={20} className="text-danger" />}
          iconBg="bg-danger-subtle"
          label={t('coordinator.withViolations')}
          value={isLoading ? '—' : (data?.internshipsWithViolations ?? 0)}
          badge={
            data && data.internshipsWithViolations > 0 ? <Badge label="!" variant="danger" /> : undefined
          }
        />
        <MetricCard
          icon={<Shield size={20} className="text-success" />}
          iconBg="bg-success-subtle"
          label={t('coordinator.complianceScore')}
          value={isLoading ? '—' : `${data?.complianceScore ?? 0}%`}
          badge={
            data ? (
              <Badge
                label={data.complianceScore >= 80 ? '✓' : '!'}
                variant={data.complianceScore >= 80 ? 'success' : 'warning'}
              />
            ) : undefined
          }
        />
      </div>

      {/* Middle row */}
      <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        {/* Pending reviews */}
        <div className="rounded-card bg-card border border-border shadow-card p-6 flex flex-col gap-4">
          <div className="flex items-center gap-2">
            <Clock size={18} className="text-warning" />
            <h2 className="text-h3 text-text-primary">{t('coordinator.pendingReviewsTitle')}</h2>
          </div>

          {isLoading ? (
            <p className="text-body-sm text-text-muted py-4 text-center">{t('coordinator.loading')}</p>
          ) : pendingRows.length === 0 ? (
            <div className="flex items-center gap-2 py-4">
              <Shield size={16} className="text-success" />
              <p className="text-body-sm text-success font-medium">{t('coordinator.noData')}</p>
            </div>
          ) : (
            <div className="space-y-3">
              {pendingRows.map((row) => (
                <div key={row.label} className="flex items-center gap-3">
                  <span className={`w-2 h-2 rounded-full flex-shrink-0 ${row.color}`} />
                  <span className="text-body-sm text-text-secondary flex-1">{row.label}</span>
                  <span className="text-body-sm font-bold text-text-primary">{row.count}</span>
                </div>
              ))}
              <div className="border-t border-border pt-3 flex items-center justify-between">
                <span className="text-caption text-text-muted">Toplam</span>
                <span className="text-body-sm font-bold text-text-primary">{pendingTotal}</span>
              </div>
            </div>
          )}

          <button
            type="button"
            onClick={() => navigate('/coordinator/applications')}
            className="mt-auto w-full rounded-control border border-border py-2 text-body-sm font-semibold text-text-secondary hover:bg-surface transition-colors"
          >
            {t('coordinator.goToApplications')}
          </button>
        </div>

        {/* Rule violations */}
        <div className="rounded-card bg-card border border-border shadow-card p-6 flex flex-col gap-4">
          <div className="flex items-center gap-2">
            <AlertTriangle size={18} className="text-danger" />
            <h2 className="text-h3 text-text-primary">{t('coordinator.ruleValidationTitle')}</h2>
          </div>

          {isLoading ? (
            <p className="text-body-sm text-text-muted py-4 text-center">{t('coordinator.loading')}</p>
          ) : (
            <div className="space-y-4">
              <div className="flex items-center justify-between rounded-lg bg-danger-subtle border border-danger/20 px-4 py-3">
                <span className="text-body-sm text-danger font-medium">{t('coordinator.withViolations')}</span>
                <span className="text-xl font-bold text-danger">{data?.internshipsWithViolations ?? 0}</span>
              </div>
              <div className="flex items-center justify-between rounded-lg bg-surface px-4 py-3">
                <span className="text-body-sm text-text-secondary">{t('coordinator.totalViolations')}</span>
                <span className="text-xl font-bold text-text-primary">{data?.totalRuleViolations ?? 0}</span>
              </div>
              <div className="space-y-1.5">
                <div className="flex items-center justify-between text-caption text-text-muted">
                  <span>{t('coordinator.complianceScore')}</span>
                  <span className="font-semibold text-text-primary">{data?.complianceScore ?? 0}%</span>
                </div>
                <div className="h-2 rounded-full bg-border overflow-hidden">
                  <div
                    className="h-full rounded-full transition-all duration-700"
                    style={{
                      width: `${data?.complianceScore ?? 0}%`,
                      background: (data?.complianceScore ?? 0) >= 80 ? '#16a34a' : '#d97706',
                    }}
                  />
                </div>
              </div>
            </div>
          )}

          <button
            type="button"
            onClick={() => navigate('/coordinator/statistics')}
            className="mt-auto w-full rounded-control border border-border py-2 text-body-sm font-semibold text-text-secondary hover:bg-surface transition-colors"
          >
            {t('coordinator.goToStatistics')}
          </button>
        </div>
      </div>

      {/* Quick links */}
      <div>
        <h2 className="text-h3 text-text-primary mb-3">{t('coordinator.quickLinks')}</h2>
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <button
            type="button"
            onClick={() => navigate('/coordinator/statistics')}
            className="rounded-card bg-card border border-border shadow-card p-5 flex items-center gap-4 hover:border-primary/40 hover:shadow-md transition-all text-left group"
          >
            <div className="w-11 h-11 rounded-xl bg-primary-subtle flex items-center justify-center flex-shrink-0 group-hover:bg-primary/20 transition-colors">
              <BarChart2 size={20} className="text-primary" />
            </div>
            <div className="flex-1">
              <p className="text-body-sm font-semibold text-text-primary">{t('coordinator.quickStatistics')}</p>
            </div>
            <ChevronRight size={16} className="text-text-muted group-hover:text-primary transition-colors" />
          </button>

          <button
            type="button"
            onClick={() => navigate('/coordinator/companies')}
            className="rounded-card bg-card border border-border shadow-card p-5 flex items-center gap-4 hover:border-primary/40 hover:shadow-md transition-all text-left group"
          >
            <div className="w-11 h-11 rounded-xl bg-primary-subtle flex items-center justify-center flex-shrink-0 group-hover:bg-primary/20 transition-colors">
              <Building2 size={20} className="text-primary" />
            </div>
            <div className="flex-1">
              <p className="text-body-sm font-semibold text-text-primary">{t('coordinator.quickCompanies')}</p>
            </div>
            <ChevronRight size={16} className="text-text-muted group-hover:text-primary transition-colors" />
          </button>
        </div>
      </div>

      {/* Notification CTA */}
      <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
        <div className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
          <div className="flex items-start gap-4">
            <div className="w-10 h-10 rounded-xl bg-primary-subtle flex items-center justify-center flex-shrink-0 mt-0.5">
              <Bell size={18} className="text-primary" />
            </div>
            <div>
              <h2 className="text-h3 text-text-primary">{t('notifications.cta.title')}</h2>
            </div>
          </div>
          <button
            type="button"
            onClick={() => navigate('/coordinator/notifications/create')}
            className="flex-shrink-0 rounded-control bg-primary px-5 py-2 text-body-sm font-semibold text-white hover:bg-primary/90 transition-colors"
          >
            {t('notifications.cta.button')}
          </button>
        </div>
      </div>
    </div>
  );
}
