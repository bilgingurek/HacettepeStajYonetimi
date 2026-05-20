import { useTranslation } from 'react-i18next';
import { Link, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  Activity,
  AlertTriangle,
  Bell,
  Building2,
  CheckCircle2,
  ChevronRight,
  ClipboardList,
  FileWarning,
  Megaphone,
  Shield,
  ShieldCheck,
  Sparkles,
  UserCog,
  Users,
} from 'lucide-react';
import { useAuth } from '../../features/auth/useAuth';
import { API_BASE_URL } from '../../services/api';
import { getAuditLogs } from '../../services/audit';
import { getInternshipStatistics } from '../../features/statistics/api';
import { getUserStats } from '../../features/coordinator/student-import/services/studentImportApi';
import { Button } from '../../components/Button';
import { DashboardBadge, MetricCard, SkeletonLine } from './_components';

async function pingHealth(): Promise<boolean> {
  try {
    const res = await fetch(`${API_BASE_URL}/api/health`);
    return res.ok;
  } catch {
    return false;
  }
}

function formatRelative(iso: string, locale: string): string {
  const date = new Date(iso);
  return date.toLocaleString(locale, {
    day: 'numeric',
    month: 'short',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export function AdminDashboardPage() {
  const { t, i18n } = useTranslation('dashboard');
  const navigate = useNavigate();
  const { user, token } = useAuth();
  const locale = i18n.language?.startsWith('tr') ? 'tr-TR' : 'en-GB';
  const firstName = user?.displayName?.split(' ')[0] ?? t('admin.fallbackName');

  const userStatsQuery = useQuery({
    queryKey: ['admin-dashboard', 'user-stats'],
    queryFn: () => getUserStats(token ?? ''),
    enabled: Boolean(token),
  });

  const statsQuery = useQuery({
    queryKey: ['admin-dashboard', 'internship-stats'],
    queryFn: () => getInternshipStatistics({}),
  });

  const auditQuery = useQuery({
    queryKey: ['admin-dashboard', 'audit-logs'],
    queryFn: () => getAuditLogs(token ?? ''),
    enabled: Boolean(token),
  });

  const healthQuery = useQuery({
    queryKey: ['admin-dashboard', 'health'],
    queryFn: pingHealth,
    refetchInterval: 60_000,
  });

  const userStats = userStatsQuery.data;
  const stats = statsQuery.data;
  const recentAudit = (auditQuery.data ?? []).slice(0, 5);

  return (
    <div className="mx-auto max-w-6xl space-y-6 pb-12">
      {/* Welcome strip */}
      <section className="rounded-card border border-border bg-card p-card-padding shadow-card">
        <div className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
          <div>
            <h2 className="text-h2 text-text-primary">{t('admin.welcome', { name: firstName })}</h2>
            <p className="mt-1 text-body-sm text-text-secondary">{t('admin.subtitleNew')}</p>
          </div>
          <div className="flex flex-wrap items-center gap-2">
            <div
              className={`inline-flex items-center gap-2 rounded-control border px-3 py-2 text-caption font-medium ${
                healthQuery.data === undefined
                  ? 'border-border bg-surface text-text-muted'
                  : healthQuery.data
                    ? 'border-success-border bg-success-subtle text-success'
                    : 'border-danger-border bg-danger-subtle text-danger'
              }`}
            >
              <Activity size={13} />
              {healthQuery.isLoading
                ? t('admin.systemStatus.checking')
                : healthQuery.data
                  ? t('admin.systemStatus.online')
                  : t('admin.systemStatus.offline')}
            </div>
            <Button onClick={() => navigate('/admin/notifications/create')}>
              <Bell size={14} />
              {t('notifications.cta.button')}
            </Button>
          </div>
        </div>
      </section>

      {/* Metric cards */}
      <section className="grid grid-cols-2 gap-4 lg:grid-cols-4">
        <MetricCard
          icon={<Users size={20} />}
          accent="primary"
          label={t('admin.metrics.totalUsers')}
          value={userStatsQuery.isLoading ? '—' : (userStats?.totalUsers ?? 0)}
        />
        <MetricCard
          icon={<ShieldCheck size={20} />}
          accent="success"
          label={t('admin.metrics.activeStudents')}
          value={userStatsQuery.isLoading ? '—' : (userStats?.activeStudents ?? 0)}
        />
        <MetricCard
          icon={<UserCog size={20} />}
          accent="warning"
          label={t('admin.metrics.pendingSetup')}
          value={userStatsQuery.isLoading ? '—' : (userStats?.pendingSetup ?? 0)}
          badge={
            userStats && userStats.pendingSetup > 0 ? (
              <DashboardBadge variant="warning">!</DashboardBadge>
            ) : undefined
          }
        />
        <MetricCard
          icon={<ClipboardList size={20} />}
          accent="info"
          label={t('admin.metrics.totalInternships')}
          value={statsQuery.isLoading ? '—' : (stats?.total ?? 0)}
        />
      </section>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        {/* Internship summary */}
        <div className="rounded-card border border-border bg-card p-card-padding shadow-card flex flex-col">
          <div className="flex items-start justify-between gap-3">
            <div>
              <h2 className="text-h3 text-text-primary flex items-center gap-2">
                <Sparkles size={16} className="text-primary" />
                {t('admin.internshipSummary.title')}
              </h2>
              <p className="mt-0.5 text-caption text-text-muted">{t('admin.internshipSummary.subtitle')}</p>
            </div>
          </div>

          {statsQuery.isLoading ? (
            <div className="mt-4 space-y-2">
              <SkeletonLine className="h-10 w-full" />
              <SkeletonLine className="h-10 w-full" />
              <SkeletonLine className="h-10 w-full" />
            </div>
          ) : (
            <div className="mt-4 space-y-3">
              <div className="flex items-center justify-between rounded-lg bg-success-subtle border border-success-border px-4 py-2.5">
                <span className="flex items-center gap-2 text-body-sm font-medium text-success">
                  <CheckCircle2 size={14} />
                  {t('admin.internshipSummary.approved')}
                </span>
                <span className="text-h3 font-bold text-text-primary">{stats?.approvedCount ?? 0}</span>
              </div>
              <div className="flex items-center justify-between rounded-lg bg-info-subtle border border-info-border px-4 py-2.5">
                <span className="flex items-center gap-2 text-body-sm font-medium text-info">
                  <ClipboardList size={14} />
                  {t('admin.internshipSummary.underReview')}
                </span>
                <span className="text-h3 font-bold text-text-primary">{stats?.underReviewCount ?? 0}</span>
              </div>
              <div className="flex items-center justify-between rounded-lg bg-danger-subtle border border-danger-border px-4 py-2.5">
                <span className="flex items-center gap-2 text-body-sm font-medium text-danger">
                  <FileWarning size={14} />
                  {t('admin.internshipSummary.rejected')}
                </span>
                <span className="text-h3 font-bold text-text-primary">{stats?.rejectedCount ?? 0}</span>
              </div>
              <div className="space-y-1.5">
                <div className="flex items-center justify-between text-caption text-text-muted">
                  <span className="inline-flex items-center gap-1.5">
                    <Shield size={12} />
                    {t('admin.internshipSummary.compliance')}
                  </span>
                  <span className="font-semibold text-text-primary">{stats?.complianceScore ?? 0}%</span>
                </div>
                <div className="h-2 rounded-full bg-border overflow-hidden">
                  <div
                    className="h-full rounded-full transition-all duration-700"
                    style={{
                      width: `${stats?.complianceScore ?? 0}%`,
                      background: (stats?.complianceScore ?? 0) >= 80 ? 'var(--color-success)' : 'var(--color-warning)',
                    }}
                  />
                </div>
              </div>
            </div>
          )}

          <button
            type="button"
            onClick={() => navigate('/coordinator/statistics')}
            className="mt-auto pt-4 inline-flex items-center justify-center gap-1 rounded-control border border-border py-2 text-body-sm font-semibold text-text-secondary hover:bg-surface transition-colors"
          >
            {t('admin.internshipSummary.openStatistics')}
            <ChevronRight size={14} />
          </button>
        </div>

        {/* Recent audit activity */}
        <div className="rounded-card border border-border bg-card p-card-padding shadow-card flex flex-col">
          <div className="flex items-start justify-between gap-3">
            <div>
              <h2 className="text-h3 text-text-primary flex items-center gap-2">
                <Activity size={16} className="text-primary" />
                {t('admin.recentActivity.title')}
              </h2>
              <p className="mt-0.5 text-caption text-text-muted">{t('admin.recentActivity.subtitle')}</p>
            </div>
            <Link to="/admin/audit-logs" className="text-caption font-medium text-primary hover:underline">
              {t('admin.recentActivity.viewAll')}
            </Link>
          </div>

          {auditQuery.isLoading ? (
            <div className="mt-4 space-y-2">
              {[0, 1, 2, 3, 4].map((i) => (
                <SkeletonLine key={i} className="h-11 w-full" />
              ))}
            </div>
          ) : auditQuery.isError ? (
            <p className="mt-4 text-body-sm text-danger">{t('admin.recentActivity.error')}</p>
          ) : recentAudit.length === 0 ? (
            <p className="mt-4 text-body-sm text-text-muted">{t('admin.recentActivity.empty')}</p>
          ) : (
            <ul className="mt-4 divide-y divide-border rounded-lg border border-border overflow-hidden">
              {recentAudit.map((log) => (
                <li
                  key={log.id}
                  className="bg-surface px-3 py-2 flex items-center gap-3"
                >
                  <DashboardBadge variant={log.status === 'SUCCESS' ? 'success' : 'danger'}>
                    {log.status === 'SUCCESS'
                      ? t('admin.recentActivity.successBadge')
                      : t('admin.recentActivity.failedBadge')}
                  </DashboardBadge>
                  <div className="min-w-0 flex-1">
                    <p className="text-body-sm font-medium text-text-primary line-clamp-1">
                      {log.actionType}
                      {log.targetEntity ? ` · ${log.targetEntity}` : ''}
                    </p>
                    <p className="text-caption text-text-muted line-clamp-1">
                      {log.email} · {formatRelative(log.createdAt, locale)}
                    </p>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </div>
      </div>

      {/* Quick links */}
      <section>
        <h2 className="text-h3 text-text-primary mb-3">{t('admin.quickLinks.title')}</h2>
        <div className="grid grid-cols-2 gap-3 md:grid-cols-3">
          <QuickLink to="/admin/student-import" label={t('admin.quickLinks.userManagement')} icon={<Users size={16} />} accent="primary" />
          <QuickLink to="/admin/audit-logs" label={t('admin.quickLinks.auditLogs')} icon={<Activity size={16} />} accent="info" />
          <QuickLink to="/admin/companies" label={t('admin.quickLinks.companies')} icon={<Building2 size={16} />} accent="success" />
          <QuickLink to="/admin/rules" label={t('admin.quickLinks.rules')} icon={<Shield size={16} />} accent="warning" />
          <QuickLink to="/admin/surveys" label={t('admin.quickLinks.surveys')} icon={<ClipboardList size={16} />} accent="primary" />
          <QuickLink to="/admin/advertisements" label={t('admin.quickLinks.announcements')} icon={<Megaphone size={16} />} accent="danger" />
        </div>
      </section>

      {userStats && userStats.pendingSetup > 0 && (
        <section className="rounded-card border border-warning-border bg-warning-subtle p-card-padding shadow-card flex items-start gap-3">
          <AlertTriangle size={18} className="text-warning shrink-0 mt-0.5" />
          <div className="flex-1">
            <p className="text-body-sm font-semibold text-text-primary">
              {userStats.pendingSetup} · {t('admin.metrics.pendingSetup')}
            </p>
            <p className="mt-0.5 text-caption text-text-secondary">{t('admin.studentImportFull')}</p>
          </div>
          <Link
            to="/admin/student-import"
            className="shrink-0 rounded-control bg-primary px-3 py-1.5 text-caption font-semibold text-primary-fg hover:bg-primary-hover transition-colors"
          >
            {t('admin.studentMgmtManageBtn')}
          </Link>
        </section>
      )}
    </div>
  );
}

function QuickLink({
  to,
  label,
  icon,
  accent,
}: {
  to: string;
  label: string;
  icon: React.ReactNode;
  accent: 'primary' | 'info' | 'success' | 'warning' | 'danger';
}) {
  const accentBg: Record<typeof accent, string> = {
    primary: 'bg-primary-subtle text-primary',
    info: 'bg-info-subtle text-info',
    success: 'bg-success-subtle text-success',
    warning: 'bg-warning-subtle text-warning',
    danger: 'bg-danger-subtle text-danger',
  };
  return (
    <Link
      to={to}
      className="rounded-card border border-border bg-card shadow-card p-4 hover:border-primary/40 hover:shadow-md transition-all flex items-center gap-3 group"
    >
      <div className={`w-9 h-9 rounded-xl flex items-center justify-center shrink-0 ${accentBg[accent]}`}>
        {icon}
      </div>
      <span className="flex-1 text-body-sm font-semibold text-text-primary">{label}</span>
      <ChevronRight size={14} className="text-text-muted group-hover:text-primary transition-colors" />
    </Link>
  );
}
