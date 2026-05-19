import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';
import { Button } from '../../../components/Button';
import { InputField } from '../../../components/InputField';

import type { FaqUpsertRequest } from '../../../types/faq';

const faqSchema = z.object({
  question: z.string().min(1).max(500),
  answer: z.string().min(1),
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

  const {
    register,
    handleSubmit,
    watch,
    setValue,
    formState: { errors },
  } = useForm<FaqFormData>({
    resolver: zodResolver(faqSchema),
    defaultValues: { question: '', answer: '', isActive: true, ...defaultValues },
  });

  const isActive = watch('isActive');

  async function onFormSubmit(data: FaqFormData) {
    await onSubmit(data);
  }

  return (
    <form onSubmit={handleSubmit(onFormSubmit)} noValidate>
      <div className="space-y-6">

        {/* Settings row (Visibility only) */}
        <div className="bg-card rounded-card border border-border p-5 shadow-sm">
          <div className="flex flex-col gap-form-label-gap max-w-xs">
            <label className="text-label text-text-primary font-sans">{t('admin:faq.visibility')}</label>
            <div className="flex p-1 bg-bg-subtle rounded-control border border-border items-center">
              <button
                type="button"
                onClick={() => setValue('isActive', true)}
                className={[
                  'flex-1 py-2 rounded-control text-body-sm font-semibold transition-all duration-150',
                  isActive ? 'bg-primary text-primary-fg shadow-sm' : 'text-text-muted hover:text-text-secondary',
                ].join(' ')}
              >
                {t('admin:faq.visibilityPublic')}
              </button>
              <button
                type="button"
                onClick={() => setValue('isActive', false)}
                className={[
                  'flex-1 py-2 rounded-control text-body-sm font-semibold transition-all duration-150',
                  !isActive ? 'bg-primary text-primary-fg shadow-sm' : 'text-text-muted hover:text-text-secondary',
                ].join(' ')}
              >
                {t('admin:faq.visibilityInternal')}
              </button>
            </div>
          </div>
        </div>

        {/* FAQ content card */}
        <div className="bg-card rounded-card border border-border shadow-card p-card-padding space-y-6">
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
