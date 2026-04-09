import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../features/auth/useAuth';
import { createFaq } from '../../services/faq';
import { AdminFaqForm } from '../../features/admin/faq/AdminFaqForm';
import type { FaqUpsertRequest } from '../../types/faq';

export function AdminFaqNewPage() {
  const { t } = useTranslation(['admin']);
  const { token } = useAuth();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [serverError, setServerError] = useState<string | null>(null);

  async function handleSubmit(data: FaqUpsertRequest) {
    setServerError(null);
    setIsSubmitting(true);
    try {
      await createFaq(token!, data);
      queryClient.invalidateQueries({ queryKey: ['admin-faqs'] });
      navigate('/admin/faq');
    } catch {
      setServerError(t('admin:faq.serverError'));
    } finally {
      setIsSubmitting(false);
    }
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
          <span className="text-text-primary font-medium">{t('admin:faq.breadcrumbNew')}</span>
        </nav>
        <h1 className="text-h1 text-text-primary">{t('admin:faq.createTitle')}</h1>
      </div>

      <AdminFaqForm
        mode="create"
        onSubmit={handleSubmit}
        isSubmitting={isSubmitting}
        serverError={serverError}
      />
    </div>
  );
}
