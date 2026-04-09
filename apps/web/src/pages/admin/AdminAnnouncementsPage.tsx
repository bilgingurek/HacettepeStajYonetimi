import { useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Megaphone, Plus, PowerOff } from 'lucide-react';
import { useAuth } from '../../features/auth/useAuth';
import { getAdminAnnouncements, deactivateAnnouncement } from '../../services/announcements';
import { Button } from '../../components/Button';

export function AdminAnnouncementsPage() {
  const { t } = useTranslation(['admin']);
  const { token } = useAuth();
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const { data: announcements, isLoading, isError } = useQuery({
    queryKey: ['admin-announcements'],
    queryFn: () => getAdminAnnouncements(token!),
    enabled: !!token,
  });

  const deactivateMutation = useMutation({
    mutationFn: (id: number) => deactivateAnnouncement(token!, id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin-announcements'] });
    },
  });

  function handleDeactivate(id: number) {
    if (!window.confirm(t('admin:announcements.deactivateConfirm'))) return;
    deactivateMutation.mutate(id);
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-start justify-between">
        <div>
          <h1 className="text-h1 text-text-primary">{t('admin:announcements.pageTitle')}</h1>
          <p className="mt-1 text-body-sm text-text-muted">
            {t('admin:announcements.pageSubtitle')}
          </p>
        </div>
        <Button onClick={() => navigate('/admin/advertisements/new')}>
          <Plus size={16} className="mr-1.5" />
          {t('admin:announcements.newButton')}
        </Button>
      </div>

      {/* Table card */}
      <div className="bg-card rounded-card border border-border shadow-card overflow-hidden">
        {isLoading && (
          <div className="px-6 py-10 text-center text-body text-text-muted">
            {t('common:loading')}
          </div>
        )}

        {isError && (
          <div className="px-6 py-10 text-center text-body text-danger">
            {t('admin:announcements.loadError')}
          </div>
        )}

        {!isLoading && !isError && announcements?.length === 0 && (
          <div className="flex flex-col items-center justify-center gap-3 px-6 py-16 text-center">
            <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-bg-subtle">
              <Megaphone size={24} className="text-text-muted" />
            </div>
            <p className="text-body text-text-muted">{t('admin:announcements.emptyState')}</p>
            <Button variant="secondary" onClick={() => navigate('/admin/advertisements/new')}>
              {t('admin:announcements.firstCreate')}
            </Button>
          </div>
        )}

        {!isLoading && !isError && announcements && announcements.length > 0 && (
          <table className="w-full">
            <thead>
              <tr className="border-b border-border bg-bg-subtle">
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider">
                  {t('admin:announcements.colTitle')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider">
                  {t('admin:announcements.colCompany')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-28">
                  {t('admin:announcements.colStatus')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-36">
                  {t('admin:announcements.colDeadline')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-36">
                  {t('admin:announcements.colCreated')}
                </th>
                <th className="px-6 py-3 text-right text-caption text-text-muted font-semibold uppercase tracking-wider w-32">
                  {t('admin:announcements.colActions')}
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-border">
              {announcements.map((ann) => (
                <tr key={ann.id} className="hover:bg-card-hover transition-colors duration-150">
                  <td className="px-6 py-4">
                    <p className="text-body font-medium text-text-primary line-clamp-1">
                      {ann.title}
                    </p>
                    <p className="text-caption text-text-muted line-clamp-1 mt-0.5">
                      {ann.content}
                    </p>
                  </td>
                  <td className="px-6 py-4 text-body-sm text-text-secondary">
                    {ann.companyName ?? '—'}
                  </td>
                  <td className="px-6 py-4">
                    <span
                      className={[
                        'inline-flex items-center px-2.5 py-0.5 rounded-badge text-caption font-semibold',
                        ann.isActive
                          ? 'bg-success-subtle text-success-fg'
                          : 'bg-bg-subtle text-text-muted',
                      ].join(' ')}
                    >
                      {ann.isActive
                        ? t('admin:announcements.statusActive')
                        : t('admin:announcements.statusInactive')}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-body-sm text-text-muted">
                    {ann.applicationDeadline
                      ? new Date(ann.applicationDeadline).toLocaleDateString()
                      : '—'}
                  </td>
                  <td className="px-6 py-4 text-body-sm text-text-muted">
                    {new Date(ann.createdAt).toLocaleDateString()}
                  </td>
                  <td className="px-6 py-4">
                    <div className="flex items-center justify-end gap-2">
                      {ann.isActive && (
                        <button
                          type="button"
                          onClick={() => handleDeactivate(ann.id)}
                          disabled={
                            deactivateMutation.isPending &&
                            deactivateMutation.variables === ann.id
                          }
                          className="flex items-center gap-1 text-body-sm text-danger font-medium hover:underline cursor-pointer bg-transparent border-none p-0 disabled:opacity-50"
                        >
                          <PowerOff size={13} />
                          {t('admin:announcements.deactivateBtn')}
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
