import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { ChevronDown } from 'lucide-react';
import { useAuth } from '../../features/auth/useAuth';
import { getActiveFaqs } from '../../services/faq';
import type { FaqResponse } from '../../types/faq';

function FaqItem({ faq }: { faq: FaqResponse }) {
  const [open, setOpen] = useState(false);

  return (
    <div className="bg-card rounded-card border border-border shadow-card overflow-hidden">
      <button
        type="button"
        onClick={() => setOpen((v) => !v)}
        className="w-full flex items-center justify-between px-6 py-5 text-left cursor-pointer bg-transparent border-none"
      >
        <span className={`text-body font-semibold transition-colors duration-150 ${open ? 'text-primary' : 'text-text-primary'}`}>
          {faq.question}
        </span>
        <ChevronDown
          size={20}
          className={`text-text-muted flex-shrink-0 ml-4 transition-transform duration-200 ${open ? 'rotate-180 text-primary' : ''}`}
        />
      </button>

      {open && (
        <div className="px-6 pb-5 text-body text-text-secondary leading-relaxed border-t border-border pt-4">
          {faq.answer}
        </div>
      )}
    </div>
  );
}

export function StudentFaqPage() {
  const { t } = useTranslation(['admin']);
  const { token } = useAuth();

  const { data: faqs, isLoading, isError } = useQuery({
    queryKey: ['active-faqs'],
    queryFn: () => getActiveFaqs(token!),
    enabled: !!token,
  });

  return (
    <div className="space-y-8">
      {/* Header */}
      <div>
        <span className="text-micro text-primary uppercase tracking-widest font-semibold">
          {t('admin:studentFaq.supportCenter')}
        </span>
        <h1 className="text-h1 text-text-primary mt-1">{t('admin:studentFaq.title')}</h1>
        <p className="mt-2 text-body text-text-secondary max-w-2xl">
          {t('admin:studentFaq.subtitle')}
        </p>
      </div>

      {/* FAQ List */}
      <div className="space-y-3 max-w-3xl">
        {isLoading && (
          <p className="text-body text-text-muted py-6 text-center">
            {t('admin:studentFaq.loading')}
          </p>
        )}

        {isError && (
          <p className="text-body text-danger py-6 text-center">
            {t('admin:studentFaq.serverError')}
          </p>
        )}

        {!isLoading && !isError && faqs?.length === 0 && (
          <p className="text-body text-text-muted py-6 text-center">
            {t('admin:studentFaq.empty')}
          </p>
        )}

        {faqs?.map((faq) => (
          <FaqItem key={faq.id} faq={faq} />
        ))}
      </div>
    </div>
  );
}
