import { useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../features/auth/useAuth';
import { getAdminFaqs, updateFaq } from '../../services/faq';
import { AdminFaqForm } from '../../features/admin/faq/AdminFaqForm';
import type { FaqUpsertRequest } from '../../types/faq';

export function AdminFaqEditPage() {
  const { t } = useTranslation(['admin', 'common']);
  const { token } = useAuth();
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [serverError, setServerError] = useState<string | null>(null);

  const { data: faqs, isLoading } = useQuery({
    queryKey: ['admin-faqs'],
    queryFn: () => getAdminFaqs(token!),
    enabled: !!token,
  });

  const faq = faqs?.find((f) => f.id === Number(id));

  async function handleSubmit(data: FaqUpsertRequest) {
    setServerError(null);
    setIsSubmitting(true);
    try {
      await updateFaq(token!, Number(id), data);
      queryClient.invalidateQueries({ queryKey: ['admin-faqs'] });
      navigate('/admin/faq');
    } catch {
      setServerError(t('admin:faq.serverError'));
    } finally {
      setIsSubmitting(false);
    }
  }

  if (isLoading) {
    return (
      <div className="py-10 text-center text-body text-text-muted">
        {t('common:loading')}
      </div>
    );
  }

  if (!faq) {
    return (
      <div className="py-10 text-center text-body text-danger">
        {t('admin:faq.serverError')}
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Breadcrumb + title */}
      <div>
        <nav className="flex gap-2 text-caption text-text-muted mb-1">
          <button
            type="button"
            onClick={() => navigate('/admin/faq')}
            className="hover:text-primary transition-colors bg-transparent border-none cursor-pointer p-0 font-sans text-caption text-text-muted"
          >
            {t('admin:faq.breadcrumbList')}
          </button>
          <span>/</span>
          <span className="text-text-primary font-medium">{t('admin:faq.breadcrumbEdit')}</span>
        </nav>
        <h1 className="text-h1 text-text-primary">{t('admin:faq.editTitle')}</h1>
      </div>

      <AdminFaqForm
        mode="edit"
        defaultValues={{ question: faq.question, answer: faq.answer, questionTr: faq.questionTr ?? '', answerTr: faq.answerTr ?? '', category: faq.category, isActive: faq.isActive }}
        onSubmit={handleSubmit}
        isSubmitting={isSubmitting}
        serverError={serverError}
      />
    </div>
  );
}
