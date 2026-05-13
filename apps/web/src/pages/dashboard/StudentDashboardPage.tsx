import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useQuery } from '@tanstack/react-query';
import {
  ShieldCheck,
  CheckCircle2,
  History,
  Bell,
  ChevronRight,
  Megaphone,
  HelpCircle,
  AlertTriangle,
  Briefcase,
  Inbox,
} from 'lucide-react';
import { useAuth } from '../../features/auth/useAuth';
import {
  getInternshipOverview,
  type EligibilityStatus,
} from '../../services/internshipApplications';
import {
  getInternshipHistory,
  type InternshipHistoryItem,
  type InternshipStatus,
} from '../../services/studentHistory';
import { listMyNotifications } from '../../services/notifications';
import type { StudentNotification } from '../../types/notification';

// ---------------------------------------------------------------------------
// Token-only styling maps
// ---------------------------------------------------------------------------

const STATUS_STYLES: Record<InternshipStatus, string> = {
  UNDER_REVIEW: 'bg-primary-subtle text-primary',
  APPROVED: 'bg-success-subtle text-success-fg',
  REJECTED: 'bg-danger-subtle text-danger',
  REVISION_REQUIRED: 'bg-warning-subtle text-warning-fg',
  DRAFT: 'bg-surface text-text-muted',
  SUBMITTED: 'bg-info-subtle text-primary',
  RULE_CHECK_FAILED: 'bg-danger-subtle text-danger',
  WAITING_COMPANY_CONFIRMATION: 'bg-warning-subtle text-warning-fg',
  WAITING_DOCUMENTS: 'bg-warning-subtle text-warning-fg',
  INVALIDATED: 'bg-surface text-text-muted',
  COMPLETED: 'bg-success-subtle text-success-fg',
};

type ToneVariant = 'success' | 'warning' | 'danger' | 'primary' | 'neutral';

const TONE_BG: Record<ToneVariant, string> = {
  success: 'bg-success-subtle text-success-fg',
  warning: 'bg-warning-subtle text-warning-fg',
  danger: 'bg-danger-subtle text-danger',
  primary: 'bg-primary-subtle text-primary',
  neutral: 'bg-surface text-text-muted',
};

const ELIGIBILITY_TONE: Record<EligibilityStatus, ToneVariant> = {
  ELIGIBLE: 'success',
  NOT_ELIGIBLE: 'warning',
  BLOCKED: 'danger',
};

// ---------------------------------------------------------------------------
// Inline subcomponents (kept in-file per task spec)
// ---------------------------------------------------------------------------

interface MetricCardProps {
  icon: React.ReactNode;
  label: string;
  value: string | number;
  tone: ToneVariant;
  badge?: string;
}

function MetricCard({ icon, label, value, tone, badge }: MetricCardProps) {
  return (
    <div className="rounded-card bg-card border border-border shadow-card p-5 flex items-center gap-4">
      <div
        className={[
          'h-11 w-11 shrink-0 flex items-center justify-center rounded-control',
          TONE_BG[tone],
        ].join(' ')}
      >
        {icon}
      </div>
      <div className="min-w-0 flex-1">
        <p className="text-caption text-text-muted uppercase tracking-wide">{label}</p>
        <div className="mt-1 flex items-center gap-2">
          <p className="text-h2 text-text-primary leading-none">{value}</p>
          {badge && (
            <span
              className={[
                'rounded-badge px-2 py-0.5 text-micro font-semibold',
                TONE_BG[tone],
              ].join(' ')}
            >
              {badge}
            </span>
          )}
        </div>
      </div>
    </div>
  );
}

interface SectionCardProps {
  icon: React.ReactNode;
  title: string;
  action?: React.ReactNode;
  children: React.ReactNode;
}

function SectionCard({ icon, title, action, children }: SectionCardProps) {
  return (
    <div className="rounded-card bg-card border border-border shadow-card p-card-padding flex flex-col gap-4">
      <div className="flex items-center justify-between gap-2">
        <div className="flex items-center gap-2">
          <span className="text-primary">{icon}</span>
          <h2 className="text-h3 text-text-primary">{title}</h2>
        </div>
        {action}
      </div>
      {children}
    </div>
  );
}

function EmptyState({ icon, message }: { icon: React.ReactNode; message: string }) {
  return (
    <div className="flex flex-col items-center gap-2 py-6 text-center">
      <span className="text-text-muted">{icon}</span>
      <p className="text-body-sm text-text-muted">{message}</p>
    </div>
  );
}

function QuickAction({
  icon,
  label,
  onClick,
}: {
  icon: React.ReactNode;
  label: string;
  onClick: () => void;
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      className="group flex items-center justify-between gap-3 rounded-control border border-border bg-surface px-control-padding-x py-2.5 text-left transition-colors hover:bg-card-hover"
    >
      <span className="flex items-center gap-2">
        <span className="text-primary">{icon}</span>
        <span className="text-body-sm font-semibold text-text-primary">{label}</span>
      </span>
      <ChevronRight
        size={14}
        className="text-text-muted transition-colors group-hover:text-primary"
      />
    </button>
  );
}

// ---------------------------------------------------------------------------
// Page
// ---------------------------------------------------------------------------

export function StudentDashboardPage() {
  const { t } = useTranslation('dashboard');
  const navigate = useNavigate();
  const { user, token } = useAuth();

  const firstName = user?.displayName?.trim().split(/\s+/)[0] || t('studentHome.fallbackName');

  // ---- Data queries (one per resource, per-widget loading/empty/error) ----

  const overviewQuery = useQuery({
    queryKey: ['student-dashboard-overview'],
    queryFn: () => getInternshipOverview(),
  });

  const historyQuery = useQuery({
    queryKey: ['student-dashboard-history'],
    queryFn: () => getInternshipHistory(),
  });

  const notificationsQuery = useQuery({
    queryKey: ['student-dashboard-notifications'],
    queryFn: () => listMyNotifications(token!),
    enabled: !!token,
  });

  // ---- Derived values ----

  const eligibility = overviewQuery.data?.mandatoryEligibilityStatus;
  const completedCoursesCount = overviewQuery.data?.completedCourses?.length ?? 0;
  const pastInternshipsCount = historyQuery.data?.length ?? 0;
  const unreadNotifications: StudentNotification[] =
    notificationsQuery.data?.filter((n) => !n.read) ?? [];
  const unreadCount = unreadNotifications.length;

  const recentHistory: InternshipHistoryItem[] = historyQuery.data?.slice(0, 3) ?? [];
  const recentUnread: StudentNotification[] = unreadNotifications.slice(0, 3);

  function formatDate(iso: string | null | undefined) {
    if (!iso) return '—';
    return new Date(iso).toLocaleDateString(undefined, {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    });
  }

  return (
    <div className="mx-auto max-w-6xl space-y-6 pb-16">
      {/* Welcome header */}
      <header className="flex flex-col gap-2 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <h1 className="text-h1 text-text-primary">
            {t('studentHome.welcome', { name: firstName })}
          </h1>
          <p className="mt-1 text-body-sm text-text-secondary">{t('studentHome.subtitle')}</p>
        </div>
        <span className="inline-flex items-center self-start rounded-badge bg-primary-subtle px-control-padding-x py-1 text-micro text-primary">
          {t('roles.STUDENT')}
        </span>
      </header>

      {/* Metric cards */}
      <section className="grid grid-cols-2 gap-4 lg:grid-cols-4">
        <MetricCard
          icon={<ShieldCheck size={20} />}
          tone={eligibility ? ELIGIBILITY_TONE[eligibility] : 'neutral'}
          label={t('studentHome.metrics.eligibility')}
          value={
            overviewQuery.isLoading
              ? '—'
              : eligibility
                ? t(`studentHome.eligibility.${eligibility}`)
                : t('studentHome.unknown')
          }
        />
        <MetricCard
          icon={<CheckCircle2 size={20} />}
          tone="primary"
          label={t('studentHome.metrics.completedCourses')}
          value={overviewQuery.isLoading ? '—' : completedCoursesCount}
        />
        <MetricCard
          icon={<History size={20} />}
          tone="primary"
          label={t('studentHome.metrics.pastInternships')}
          value={historyQuery.isLoading ? '—' : pastInternshipsCount}
        />
        <MetricCard
          icon={<Bell size={20} />}
          tone={unreadCount > 0 ? 'warning' : 'neutral'}
          label={t('studentHome.metrics.unreadNotifications')}
          value={notificationsQuery.isLoading ? '—' : unreadCount}
          badge={unreadCount > 0 ? t('studentHome.metrics.newBadge') : undefined}
        />
      </section>

      {/* Two-column layout */}
      <section className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        {/* Left column */}
        <div className="space-y-6 lg:col-span-2">
          {/* Recent history widget */}
          <SectionCard
            icon={<History size={18} />}
            title={t('studentHome.history.title')}
            action={
              <button
                type="button"
                onClick={() => navigate('/student/history')}
                className="flex items-center gap-1 text-body-sm font-semibold text-primary hover:underline"
              >
                {t('studentHome.history.viewAll')}
                <ChevronRight size={14} />
              </button>
            }
          >
            {historyQuery.isLoading && (
              <p className="text-body-sm text-text-muted">{t('studentHome.loading')}</p>
            )}
            {!historyQuery.isLoading && historyQuery.isError && (
              <p className="text-body-sm text-danger">{t('studentHome.history.error')}</p>
            )}
            {!historyQuery.isLoading && !historyQuery.isError && recentHistory.length === 0 && (
              <EmptyState
                icon={<Inbox size={28} />}
                message={t('studentHome.history.empty')}
              />
            )}
            {!historyQuery.isLoading && !historyQuery.isError && recentHistory.length > 0 && (
              <ul className="divide-y divide-border">
                {recentHistory.map((item) => (
                  <li
                    key={item.internshipId}
                    className="flex items-center justify-between gap-3 py-3 first:pt-0 last:pb-0"
                  >
                    <div className="min-w-0">
                      <div className="flex items-center gap-2">
                        <span className="rounded-badge bg-primary-subtle px-2 py-0.5 text-micro font-semibold text-primary">
                          {item.courseCode ?? '—'}
                        </span>
                        <p className="truncate text-body-sm font-semibold text-text-primary">
                          {item.title ?? '—'}
                        </p>
                      </div>
                      <p className="mt-1 text-caption text-text-muted">
                        {formatDate(item.submittedAt)}
                      </p>
                    </div>
                    <span
                      className={[
                        'shrink-0 rounded-badge px-2.5 py-0.5 text-caption font-semibold',
                        STATUS_STYLES[item.status] ?? 'bg-surface text-text-muted',
                      ].join(' ')}
                    >
                      {t(`studentHome.status.${item.status}`, item.status)}
                    </span>
                  </li>
                ))}
              </ul>
            )}
          </SectionCard>

          {/* Notifications widget */}
          <SectionCard
            icon={<Bell size={18} />}
            title={t('studentHome.notifications.title')}
            action={
              <button
                type="button"
                onClick={() => navigate('/student/notifications')}
                className="flex items-center gap-1 text-body-sm font-semibold text-primary hover:underline"
              >
                {t('studentHome.notifications.viewAll')}
                <ChevronRight size={14} />
              </button>
            }
          >
            {notificationsQuery.isLoading && (
              <p className="text-body-sm text-text-muted">{t('studentHome.loading')}</p>
            )}
            {!notificationsQuery.isLoading && notificationsQuery.isError && (
              <p className="text-body-sm text-danger">{t('studentHome.notifications.error')}</p>
            )}
            {!notificationsQuery.isLoading && !notificationsQuery.isError && recentUnread.length === 0 && (
              <EmptyState
                icon={<Inbox size={28} />}
                message={t('studentHome.notifications.empty')}
              />
            )}
            {!notificationsQuery.isLoading && !notificationsQuery.isError && recentUnread.length > 0 && (
              <ul className="divide-y divide-border">
                {recentUnread.map((n) => (
                  <li
                    key={n.id}
                    className="flex items-start gap-3 py-3 first:pt-0 last:pb-0"
                  >
                    <span className="mt-1 h-2 w-2 shrink-0 rounded-badge bg-primary" aria-hidden />
                    <div className="min-w-0 flex-1">
                      <p className="truncate text-body-sm font-semibold text-text-primary">
                        {n.title}
                      </p>
                      <p className="mt-0.5 line-clamp-2 text-body-sm text-text-secondary">
                        {n.message}
                      </p>
                      <p className="mt-1 text-caption text-text-muted">
                        {formatDate(n.createdAt)}
                      </p>
                    </div>
                  </li>
                ))}
              </ul>
            )}
          </SectionCard>
        </div>

        {/* Right column */}
        <div className="space-y-6">
          <SectionCard
            icon={<Briefcase size={18} />}
            title={t('studentHome.quickActions.title')}
          >
            <div className="flex flex-col gap-2">
              <QuickAction
                icon={<Briefcase size={16} />}
                label={t('studentHome.quickActions.apply')}
                onClick={() => navigate('/student/applications')}
              />
              <QuickAction
                icon={<History size={16} />}
                label={t('studentHome.quickActions.history')}
                onClick={() => navigate('/student/history')}
              />
              <QuickAction
                icon={<Bell size={16} />}
                label={t('studentHome.quickActions.notifications')}
                onClick={() => navigate('/student/notifications')}
              />
              <QuickAction
                icon={<Megaphone size={16} />}
                label={t('studentHome.quickActions.advertisements')}
                onClick={() => navigate('/student/advertisements')}
              />
            </div>
          </SectionCard>

          <SectionCard
            icon={<HelpCircle size={18} />}
            title={t('studentHome.help.title')}
          >
            <p className="text-body-sm text-text-secondary">{t('studentHome.help.description')}</p>
            <button
              type="button"
              onClick={() => navigate('/help')}
              className="self-start rounded-control bg-primary px-control-padding-x py-control-padding-y text-button text-white hover:bg-primary/90 transition-opacity"
            >
              {t('studentHome.help.cta')}
            </button>
          </SectionCard>

          {eligibility === 'NOT_ELIGIBLE' || eligibility === 'BLOCKED' ? (
            <div className="rounded-card border border-border bg-warning-subtle p-card-padding flex items-start gap-3">
              <AlertTriangle size={18} className="shrink-0 text-warning-fg mt-0.5" />
              <div>
                <p className="text-body-sm font-semibold text-text-primary">
                  {t(`studentHome.eligibilityNotice.${eligibility}.title`)}
                </p>
                <p className="mt-1 text-body-sm text-text-secondary">
                  {t(`studentHome.eligibilityNotice.${eligibility}.body`)}
                </p>
              </div>
            </div>
          ) : null}
        </div>
      </section>
    </div>
  );
}
