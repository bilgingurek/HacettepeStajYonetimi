import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';
import { Languages } from 'lucide-react';
import { Button } from '../../../components/Button';
import { InputField } from '../../../components/InputField';
import type { FaqUpsertRequest } from '../../../types/faq';

async function translateText(text: string): Promise<string> {
  const res = await fetch(
    `https://api.mymemory.translated.net/get?q=${encodeURIComponent(text)}&langpair=en|tr`
  );
  const data = await res.json();
  return data.responseData?.translatedText ?? '';
}

const faqSchema = z.object({
  question: z.string().min(1).max(500),
  answer: z.string().min(1),
  questionTr: z.string().max(500).optional(),
  answerTr: z.string().optional(),
  isActive: z.boolean(),
});

type FaqFormData = z.infer<typeof faqSchema>;

interface AdminFaqFormProps {
  defaultValues?: Partial<FaqFormData>;
  onSubmit: (data: FaqUpsertRequest) => Promise<void>;
  isSubmitting?: boolean;
  serverError?: string | null;
  mode: 'create' | 'edit';
}

function TextareaField({
  label,
  placeholder,
  error,
  rows = 8,
  ...rest
}: React.TextareaHTMLAttributes<HTMLTextAreaElement> & {
  label: string;
  placeholder?: string;
  error?: string;
  rows?: number;
}) {
  return (
    <div className="flex flex-col gap-form-label-gap">
      <label className="text-label text-text-primary font-sans">{label}</label>
      <textarea
        rows={rows}
        placeholder={placeholder}
        className={[
          'w-full px-4 py-3 rounded-control border bg-surface text-text-primary text-body font-sans',
          'focus:outline-none focus:shadow-focus transition-colors duration-150 resize-y',
          error ? 'border-danger focus:border-danger' : 'border-border focus:border-primary',
        ].join(' ')}
        {...rest}
      />
      {error && <span className="text-body-sm text-danger font-sans">{error}</span>}
    </div>
  );
}

export function AdminFaqForm({
  defaultValues,
  onSubmit,
  isSubmitting = false,
  serverError,
  mode,
}: AdminFaqFormProps) {
  const { t } = useTranslation(['admin']);
  const navigate = useNavigate();
  const [isTranslating, setIsTranslating] = useState(false);

  const {
    register,
    handleSubmit,
    watch,
    setValue,
    getValues,
    formState: { errors },
  } = useForm<FaqFormData>({
    resolver: zodResolver(faqSchema),
    defaultValues: { question: '', answer: '', questionTr: '', answerTr: '', isActive: true, ...defaultValues },
  });

  const isActive = watch('isActive');

  async function handleAutoTranslate() {
    const question = getValues('question');
    const answer = getValues('answer');
    if (!question && !answer) return;
    setIsTranslating(true);
    try {
      const [qTr, aTr] = await Promise.all([
        question ? translateText(question) : Promise.resolve(''),
        answer   ? translateText(answer)   : Promise.resolve(''),
      ]);
      if (qTr) setValue('questionTr', qTr);
      if (aTr) setValue('answerTr', aTr);
    } finally {
      setIsTranslating(false);
    }
  }

  async function onFormSubmit(data: FaqFormData) {
    await onSubmit(data);
  }

  return (
    <form onSubmit={handleSubmit(onFormSubmit)} noValidate>
      <div className="space-y-6">

        {/* Visibility toggle */}
        <div className="bg-card rounded-card border border-border shadow-card p-card-padding">
          <div className="flex flex-col gap-form-label-gap">
            <span className="text-label text-text-primary font-sans">{t('admin:faq.visibility')}</span>
            <div className="flex p-1 bg-bg-subtle rounded-control border border-border w-fit">
              <button
                type="button"
                onClick={() => setValue('isActive', true)}
                className={[
                  'px-5 py-2 rounded text-body-sm font-semibold transition-colors duration-150',
                  isActive ? 'bg-primary text-primary-fg shadow-xs' : 'text-text-muted hover:text-text-secondary',
                ].join(' ')}
              >
                {t('admin:faq.visibilityPublic')}
              </button>
              <button
                type="button"
                onClick={() => setValue('isActive', false)}
                className={[
                  'px-5 py-2 rounded text-body-sm font-semibold transition-colors duration-150',
                  !isActive ? 'bg-primary text-primary-fg shadow-xs' : 'text-text-muted hover:text-text-secondary',
                ].join(' ')}
              >
                {t('admin:faq.visibilityInternal')}
              </button>
            </div>
          </div>
        </div>

        {/* EN + TR columns */}
        <div className="flex items-center justify-center">
          <button
            type="button"
            onClick={handleAutoTranslate}
            disabled={isTranslating}
            className="flex items-center gap-2 px-4 py-2 rounded-control border border-primary text-primary text-body-sm font-semibold bg-primary-subtle hover:bg-primary-muted transition-colors duration-150 disabled:opacity-50 disabled:cursor-not-allowed"
          >
            <Languages size={16} />
            {isTranslating ? t('admin:faq.translating') : t('admin:faq.autoTranslate')}
          </button>
        </div>

        <div className="grid grid-cols-2 gap-6">
          {/* English */}
          <div className="bg-card rounded-card border border-border shadow-card p-card-padding space-y-5">
            <div className="flex items-center gap-2 pb-2 border-b border-border">
              <span className="text-micro font-semibold uppercase tracking-widest text-text-muted">🇬🇧</span>
              <span className="text-h4 text-text-primary">{t('admin:faq.langEn')}</span>
            </div>
            <InputField
              label={t('admin:faq.question')}
              placeholder={t('admin:faq.questionPlaceholder')}
              error={errors.question?.message}
              {...register('question')}
            />
            <TextareaField
              label={t('admin:faq.answer')}
              placeholder={t('admin:faq.answerPlaceholder')}
              error={errors.answer?.message}
              rows={8}
              {...register('answer')}
            />
          </div>

          {/* Turkish */}
          <div className="bg-card rounded-card border border-border shadow-card p-card-padding space-y-5">
            <div className="flex items-center gap-2 pb-2 border-b border-border">
              <span className="text-micro font-semibold uppercase tracking-widest text-text-muted">🇹🇷</span>
              <span className="text-h4 text-text-primary">{t('admin:faq.langTr')}</span>
            </div>
            <InputField
              label={t('admin:faq.questionTr')}
              placeholder={t('admin:faq.questionTrPlaceholder')}
              error={errors.questionTr?.message}
              {...register('questionTr')}
            />
            <TextareaField
              label={t('admin:faq.answerTr')}
              placeholder={t('admin:faq.answerTrPlaceholder')}
              error={errors.answerTr?.message}
              rows={8}
              {...register('answerTr')}
            />
          </div>
        </div>

        {/* Server error */}
        {serverError && (
          <div className="bg-danger-subtle border border-danger-border rounded-control px-4 py-3 text-body text-danger-fg font-sans">
            {serverError}
          </div>
        )}

        {/* Actions */}
        <div className="flex items-center justify-end gap-3">
          <Button type="button" variant="secondary" onClick={() => navigate('/admin/faq')}>
            {t('admin:faq.cancel')}
          </Button>
          <Button type="submit" loading={isSubmitting}>
            {mode === 'create' ? t('admin:faq.publish') : t('admin:faq.saveChanges')}
          </Button>
        </div>
      </div>
    </form>
  );
}
