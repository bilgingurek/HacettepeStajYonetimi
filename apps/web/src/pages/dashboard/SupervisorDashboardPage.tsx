import { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { Bell, CalendarClock, ChevronRight, Megaphone, UserCog } from 'lucide-react';
import { useAuth } from '../../features/auth/useAuth';
import { getActiveAnnouncements } from '../../services/announcements';
import { listMyNotifications } from '../../services/notifications';
import { DashboardBadge, SkeletonLine } from './_components';

function formatDate(iso: string | null, locale: string) {
  if (!iso) return null;
  return new Date(iso).toLocaleDateString(locale, { day: 'numeric', month: 'short', year: 'numeric' });
}

export function SupervisorDashboardPage() {
  const { t, i18n } = useTranslation('dashboard');
  const { user, token } = useAuth();
  const locale = i18n.language?.startsWith('tr') ? 'tr-TR' : 'en-GB';
  const firstName = user?.displayName?.split(' ')[0] ?? t('supervisor.fallbackName');

  const announcementsQuery = useQuery({
    queryKey: ['supervisor-dashboard', 'announcements'],
    queryFn: () => getActiveAnnouncements(token ?? ''),
    enabled: Boolean(token),
  });

  const notificationsQuery = useQuery({
    queryKey: ['supervisor-dashboard', 'notifications'],
    queryFn: () => listMyNotifications(token ?? ''),
    enabled: Boolean(token),
  });

  const announcements = (announcementsQuery.data ?? []).slice(0, 4);
  const notifications = (notificationsQuery.data ?? []).slice(0, 4);
  const unreadCount = useMemo(
    () => (notificationsQuery.data ?? []).filter((n) => !n.read).length,
    [notificationsQuery.data],
  );

  // TODO(backend): a supervisor-specific "assigned students" + "evaluation forms" API does
  // not exist yet. Once /api/supervisor/students (or equivalent) ships, surface that data
  // here as a dedicated card. Until then we only show data the supervisor actually has
  // access to (announcements, notifications, their profile).

  return (
    <div className="mx-auto max-w-6xl space-y-6 pb-12">
      {/* Welcome strip */}
      <section className="rounded-card border border-border bg-card p-card-padding shadow-card">
        <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <h2 className="text-h2 text-text-primary">{t('supervisor.welcome', { name: firstName })}</h2>
            <p className="mt-1 text-body-sm text-text-secondary">{t('supervisor.subtitle')}</p>
          </div>
          <Link
            to="/profile"
            className="inline-flex items-center gap-2 rounded-control border border-border bg-surface px-4 py-2 text-body-sm font-semibold text-text-primary hover:bg-card-hover transition-colors"
          >
            <UserCog size={15} />
            {t('supervisor.profile.cta')}
          </Link>
        </div>
      </section>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        {/* Announcements */}
        <div className="rounded-card border border-border bg-card p-card-padding shadow-card flex flex-col">
          <div className="flex items-start justify-between gap-3">
            <div>
              <h2 className="text-h3 text-text-primary flex items-center gap-2">
                <Megaphone size={16} className="text-primary" />
                {t('supervisor.announcements.title')}
              </h2>
              <p className="mt-0.5 text-caption text-text-muted">{t('supervisor.announcements.subtitle')}</p>
            </div>
          </div>

          {announcementsQuery.isLoading ? (
            <div className="mt-4 space-y-2">
              {[0, 1, 2].map((i) => (
                <SkeletonLine key={i} className="h-14 w-full" />
              ))}
            </div>
          ) : announcementsQuery.isError ? (
            <p className="mt-4 text-body-sm text-danger">{t('supervisor.announcements.error')}</p>
          ) : announcements.length === 0 ? (
            <p className="mt-4 text-body-sm text-text-muted">{t('supervisor.announcements.empty')}</p>
          ) : (
            <ul className="mt-4 space-y-3">
              {announcements.map((a) => (
                <li key={a.id} className="rounded-lg border border-border bg-surface px-3 py-2.5">
                  <div className="flex items-start justify-between gap-3">
                    <p className="text-body-sm font-semibold text-text-primary line-clamp-1">{a.title}</p>
                    {a.companyName && (
                      <span className="text-caption text-text-muted shrink-0">{a.companyName}</span>
                    )}
                  </div>
                  <p className="mt-1 text-caption text-text-secondary line-clamp-2">{a.content}</p>
                  {a.applicationDeadline && (
                    <p className="mt-1.5 inline-flex items-center gap-1 text-caption text-text-muted">
                      <CalendarClock size={12} />
                      {t('supervisor.announcements.deadlineLabel')}{' '}
                      <span className="font-medium text-text-primary">
                        {formatDate(a.applicationDeadline, locale)}
                      </span>
                    </p>
                  )}
                </li>
              ))}
            </ul>
          )}
        </div>

        {/* Notifications */}
        <div className="rounded-card border border-border bg-card p-card-padding shadow-card flex flex-col">
          <div className="flex items-start justify-between gap-3">
            <div>
              <h2 className="text-h3 text-text-primary flex items-center gap-2">
                <Bell size={16} className="text-primary" />
                {t('supervisor.notifications.title')}
                {unreadCount > 0 && (
                  <DashboardBadge variant="warning">
                    {unreadCount} {t('supervisor.notifications.unreadBadge')}
                  </DashboardBadge>
                )}
              </h2>
              <p className="mt-0.5 text-caption text-text-muted">{t('supervisor.notifications.subtitle')}</p>
            </div>
          </div>

          {notificationsQuery.isLoading ? (
            <div className="mt-4 space-y-2">
              {[0, 1, 2].map((i) => (
                <SkeletonLine key={i} className="h-14 w-full" />
              ))}
            </div>
          ) : notificationsQuery.isError ? (
            <p className="mt-4 text-body-sm text-danger">{t('supervisor.notifications.error')}</p>
          ) : notifications.length === 0 ? (
            <p className="mt-4 text-body-sm text-text-muted">{t('supervisor.notifications.empty')}</p>
          ) : (
            <ul className="mt-4 space-y-2">
              {notifications.map((n) => (
                <li
                  key={n.id}
                  className={`rounded-lg border px-3 py-2.5 ${
                    n.read ? 'border-border bg-surface' : 'border-warning-border bg-warning-subtle'
                  }`}
                >
                  <div className="flex items-start justify-between gap-3">
                    <p className="text-body-sm font-semibold text-text-primary line-clamp-1">{n.title}</p>
                    <span className="text-caption text-text-muted shrink-0">
                      {formatDate(n.createdAt, locale)}
                    </span>
                  </div>
                  <p className="mt-1 text-caption text-text-secondary line-clamp-2">{n.message}</p>
                </li>
              ))}
            </ul>
          )}
        </div>
      </div>
    </div>
  );
}
