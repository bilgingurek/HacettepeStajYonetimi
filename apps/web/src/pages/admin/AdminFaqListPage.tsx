import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../features/auth/useAuth';
import { getAdminFaqs, hardDeleteFaq } from '../../services/faq';
import { Button } from '../../components/Button';
import i18n from '../../i18n/i18n';

export function AdminFaqListPage() {
  const { t } = useTranslation(['admin', 'common']);
  const { token } = useAuth();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [deletingId, setDeletingId] = useState<number | null>(null);

  const { data: faqs, isLoading, isError } = useQuery({
    queryKey: ['admin-faqs'],
    queryFn: () => getAdminFaqs(token!),
    enabled: !!token,
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => hardDeleteFaq(token!, id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin-faqs'] });
      setDeletingId(null);
    },
  });

  function handleDeleteClick(id: number) {
    if (!window.confirm(t('admin:faq.deleteConfirm'))) return;
    setDeletingId(id);
    deleteMutation.mutate(id);
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-start justify-between">
        <div>
          <h1 className="text-h1 text-text-primary">{t('admin:faq.title')}</h1>
          <p className="mt-1 text-body-sm text-text-secondary">{t('admin:faq.subtitle')}</p>
        </div>
        <Button onClick={() => navigate('/admin/faq/new')}>
          {t('admin:faq.newEntry')}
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
            {t('admin:faq.serverError')}
          </div>
        )}

        {!isLoading && !isError && faqs?.length === 0 && (
          <div className="px-6 py-10 text-center text-body text-text-muted">
            {t('admin:faq.emptyState')}
          </div>
        )}

        {!isLoading && !isError && faqs && faqs.length > 0 && (
          <table className="w-full">
            <thead>
              <tr className="border-b border-border bg-bg-subtle">
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider">
                  {t('admin:faq.tableQuestion')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-28">
                  {t('admin:faq.tableStatus')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-36">
                  {t('admin:faq.tableCreated')}
                </th>
                <th className="px-6 py-3 text-right text-caption text-text-muted font-semibold uppercase tracking-wider w-32">
                  {t('admin:faq.tableActions')}
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-border">
              {faqs.map((faq) => {
                const isTr = i18n.language?.startsWith('tr');
                const displayQuestion = isTr && faq.questionTr ? faq.questionTr : faq.question;
                return (
                <tr key={faq.id} className="hover:bg-card-hover transition-colors duration-150">
                  <td className="px-6 py-4">
                    <span className="text-body text-text-primary font-medium line-clamp-2">
                      {displayQuestion}
                    </span>
                  </td>
                  <td className="px-6 py-4">
                    <span
                      className={[
                        'inline-flex items-center px-2.5 py-0.5 rounded-badge text-caption font-semibold',
                        faq.isActive
                          ? 'bg-success-subtle text-success-fg'
                          : 'bg-bg-subtle text-text-muted',
                      ].join(' ')}
                    >
                      {faq.isActive
                        ? t('admin:faq.statusActive')
                        : t('admin:faq.statusInactive')}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-body-sm text-text-muted">
                    {new Date(faq.createdAt).toLocaleDateString()}
                  </td>
                  <td className="px-6 py-4">
                    <div className="flex items-center justify-end gap-2">
                      <button
                        onClick={() => navigate(`/admin/faq/${faq.id}/edit`)}
                        className="text-body-sm text-primary font-medium hover:underline cursor-pointer bg-transparent border-none p-0"
                      >
                        {t('admin:faq.edit')}
                      </button>
                      <button
                        onClick={() => handleDeleteClick(faq.id)}
                        disabled={deletingId === faq.id}
                        className="text-body-sm text-danger font-medium hover:underline cursor-pointer bg-transparent border-none p-0 disabled:opacity-50"
                      >
                        {t('admin:faq.delete')}
                      </button>
                    </div>
                  </td>
                </tr>
              )})}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
