import { useEffect, useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { ChevronDown } from 'lucide-react';
import i18n from '../../i18n/i18n';
import { useAuth } from '../../features/auth/useAuth';
import { getActiveFaqs, getFaqCategories } from '../../services/faq';
import type { FaqResponse } from '../../types/faq';

function FaqItem({ faq, index, isOpen, onToggle }: { faq: FaqResponse; index: number; isOpen: boolean; onToggle: () => void }) {
  const [visible, setVisible] = useState(false);

  useEffect(() => {
    const timeout = setTimeout(() => setVisible(true), index * 80);
    return () => clearTimeout(timeout);
  }, [index]);

  const isTr = i18n.language?.startsWith('tr');
  const question = isTr && faq.questionTr ? faq.questionTr : faq.question;
  const answer = isTr && faq.answerTr ? faq.answerTr : faq.answer;

  return (
    <div
      style={{
        opacity: visible ? 1 : 0,
        transform: visible ? 'translateY(0)' : 'translateY(16px)',
        transition: `opacity 0.35s ease ${index * 0.06}s, transform 0.35s ease ${index * 0.06}s`,
      }}
      className="bg-card rounded-card border border-border shadow-card overflow-hidden"
    >
      <button
        type="button"
        onClick={onToggle}
        className="w-full flex items-center justify-between px-6 py-5 text-left cursor-pointer bg-transparent border-none"
      >
        <span className={`text-body font-semibold transition-colors duration-150 pr-4 ${isOpen ? 'text-primary' : 'text-text-primary'}`}>
          {question}
        </span>
        <ChevronDown
          size={20}
          className="text-text-muted flex-shrink-0 transition-transform duration-300"
          style={{ transform: isOpen ? 'rotate(180deg)' : 'rotate(0deg)', color: isOpen ? 'var(--color-primary)' : undefined }}
        />
      </button>

      <div
        style={{
          maxHeight: isOpen ? '500px' : '0px',
          overflow: 'hidden',
          transition: 'max-height 0.3s ease',
        }}
      >
        <div className="px-6 pb-5 pt-1 text-body text-text-secondary leading-relaxed border-t border-border">
          {answer}
        </div>
      </div>
    </div>
  );
}

export function StudentFaqPage() {
  const { t } = useTranslation(['admin']);
  const { token } = useAuth();

  const [openId, setOpenId] = useState<number | null>(null);
  const [filterCategory, setFilterCategory] = useState('All');

  const { data: faqs, isLoading, isError } = useQuery({
    queryKey: ['active-faqs'],
    queryFn: () => getActiveFaqs(token!),
    enabled: !!token,
  });

  const { data: categoryList } = useQuery({
    queryKey: ['faq-categories'],
    queryFn: () => getFaqCategories(token!),
    enabled: !!token,
  });

  const categories = ['All', ...(categoryList || [])];

  const filteredFaqs = faqs?.filter((faq) => {
    return filterCategory === 'All' || faq.category === filterCategory;
  });

  return (
    <div className="space-y-8">
      <h1 className="text-h1 text-text-primary">{t('admin:studentFaq.title')}</h1>

      {/* Filter Chips */}
      <div className="flex flex-wrap gap-2">
        {categories.map((cat) => (
          <button
            key={cat}
            onClick={() => {
              setFilterCategory(cat);
              setOpenId(null);
            }}
            className={[
              'px-4 py-2 rounded-full text-caption font-semibold transition-all duration-200 border cursor-pointer',
              filterCategory === cat
                ? 'bg-primary text-primary-fg border-primary shadow-sm'
                : 'bg-card text-text-secondary border-border hover:border-primary-subtle'
            ].join(' ')}
          >
            {cat === 'All' ? t('admin:faq.categoryAll') : t(`admin:faq.categories.${cat}`)}
          </button>
        ))}
      </div>

      {/* FAQ List */}
      <div className="space-y-3">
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

        {!isLoading && !isError && filteredFaqs?.length === 0 && (
          <p className="text-body text-text-muted py-6 text-center">
            {t('admin:studentFaq.empty')}
          </p>
        )}

        {filteredFaqs?.map((faq, i) => (
          <FaqItem
            key={faq.id}
            faq={faq}
            index={i}
            isOpen={openId === faq.id}
            onToggle={() => setOpenId(openId === faq.id ? null : faq.id)}
          />
        ))}
      </div>
    </div>
  );
}
