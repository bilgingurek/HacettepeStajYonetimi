import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../features/auth/useAuth';
import { getAdminFaqs, hardDeleteFaq, getFaqCategories } from '../../services/faq';
import { Button } from '../../components/Button';
import { ConfirmModal } from '../../components/ConfirmModal';
import i18n from '../../i18n/i18n';

export function AdminFaqListPage() {
  const { t } = useTranslation(['admin', 'common']);
  const { token } = useAuth();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [deletingId, setDeletingId] = useState<number | null>(null);
  const [isDeleteModalOpen, setIsDeleteModalOpen] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');
  const [filterCategory, setFilterCategory] = useState('All');

  const { data: faqs, isLoading, isError } = useQuery({
    queryKey: ['admin-faqs'],
    queryFn: () => getAdminFaqs(token!),
    enabled: !!token,
  });

  const { data: categoryList, isLoading: isCatsLoading } = useQuery({
    queryKey: ['faq-categories'],
    queryFn: () => getFaqCategories(token!),
    enabled: !!token,
  });

  const categories = ['All', ...(categoryList || [])];

  const filteredFaqs = faqs?.filter((faq) => {
    const isTr = i18n.language?.startsWith('tr');
    const question = (isTr && faq.questionTr ? faq.questionTr : faq.question).toLowerCase();
    const matchesSearch = question.includes(searchTerm.toLowerCase());
    const matchesCategory = filterCategory === 'All' || faq.category === filterCategory;
    return matchesSearch && matchesCategory;
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => hardDeleteFaq(token!, id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin-faqs'] });
      setDeletingId(null);
      setIsDeleteModalOpen(false);
    },
  });

  function handleDeleteClick(id: number) {
    setDeletingId(id);
    setIsDeleteModalOpen(true);
  }

  function handleConfirmDelete() {
    if (deletingId) {
      deleteMutation.mutate(deletingId);
    }
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-start justify-between">
        <div>
          <h1 className="text-h1 text-text-primary">{t('admin:faq.title')}</h1>
        </div>
        <Button onClick={() => navigate('/admin/faq/new')}>
          {t('admin:faq.newEntry')}
        </Button>
      </div>

      {/* Filters bar */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4 bg-card p-4 rounded-card border border-border shadow-sm">
        <div className="flex flex-col gap-1.5">
          <label className="text-caption font-semibold text-text-muted uppercase">{t('admin:faq.search')}</label>
          <input
            type="text"
            placeholder={t('admin:faq.searchPlaceholder')}
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="w-full px-4 py-2 rounded-control border border-border bg-surface text-text-primary text-body focus:outline-none focus:shadow-focus transition-all"
          />
        </div>
        <div className="flex flex-col gap-1.5">
          <label className="text-caption font-semibold text-text-muted uppercase">{t('admin:faq.category')}</label>
          <select
            value={filterCategory}
            onChange={(e) => setFilterCategory(e.target.value)}
            className="w-full px-4 py-2 rounded-control border border-border bg-surface text-text-primary text-body focus:outline-none focus:shadow-focus"
          >
            {categories.map(cat => (
              <option key={cat} value={cat}>
                {cat === 'All' ? t('admin:faq.categoryAll') : t(`admin:faq.categories.${cat}`)}
              </option>
            ))}
          </select>
        </div>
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

        {!isLoading && !isError && filteredFaqs?.length === 0 && (
          <div className="px-6 py-10 text-center text-body text-text-muted">
            {t('admin:faq.emptyState')}
          </div>
        )}

        {!isLoading && !isError && filteredFaqs && filteredFaqs.length > 0 && (
          <table className="w-full">
            <thead>
              <tr className="border-b border-border bg-bg-subtle">
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider">
                  {t('admin:faq.tableQuestion')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-32">
                  {t('admin:faq.category')}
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
              {filteredFaqs.map((faq) => {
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
                    <span className="px-2 py-1 rounded-badge bg-bg-subtle text-caption text-text-secondary border border-border">
                      {t(`admin:faq.categories.${faq.category}`)}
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

      <ConfirmModal
        isOpen={isDeleteModalOpen}
        onClose={() => setIsDeleteModalOpen(false)}
        onConfirm={handleConfirmDelete}
        title={t('admin:faq.deleteTitle')}
        description={t('admin:faq.deleteConfirm')}
        confirmText={t('admin:faq.delete')}
        cancelText={t('common:cancel')}
        variant="danger"
        isLoading={deleteMutation.isPending}
      />
    </div>
  );
}
