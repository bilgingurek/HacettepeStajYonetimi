import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { useTranslation } from 'react-i18next';
import { ChevronLeft } from 'lucide-react';
import { useAuth } from '../../features/auth/useAuth';
import { createAnnouncement } from '../../services/announcements';
import { Button } from '../../components/Button';
import { InputField } from '../../components/InputField';

const buildSchema = (t: (k: string) => string) =>
  z.object({
    title: z
      .string()
      .min(1, t('admin:announcements.fieldTitle') + ' is required')
      .max(200),
    content: z.string().min(1, t('admin:announcements.fieldContent') + ' is required'),
    companyName: z.string().max(150).optional(),
    applicationDeadline: z.string().optional(),
  });

type FormData = z.infer<ReturnType<typeof buildSchema>>;

export function AdminAnnouncementNewPage() {
  const { t } = useTranslation(['admin', 'common']);
  const { token } = useAuth();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [serverError, setServerError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<FormData>({ resolver: zodResolver(buildSchema(t)) });

  async function onSubmit(data: FormData) {
    setServerError(null);
    try {
      await createAnnouncement(token!, {
        title: data.title,
        content: data.content,
        companyName: data.companyName || undefined,
        applicationDeadline: data.applicationDeadline || undefined,
      });
      queryClient.invalidateQueries({ queryKey: ['admin-announcements'] });
      navigate('/admin/advertisements');
    } catch {
      setServerError(t('admin:announcements.serverError'));
    }
  }

  return (
    <div className="space-y-6 max-w-2xl mx-auto">
      {/* Breadcrumb */}
      <div>
        <button
          type="button"
          onClick={() => navigate('/admin/advertisements')}
          className="flex items-center gap-1.5 text-sm text-text-muted hover:text-text-primary transition-colors mb-4"
        >
          <ChevronLeft size={16} />
          {t('admin:announcements.breadcrumbList')}
        </button>
        <nav className="flex gap-2 text-caption text-text-muted mb-1">
          <button
            type="button"
            onClick={() => navigate('/admin/advertisements')}
            className="hover:text-primary transition-colors bg-transparent border-none cursor-pointer p-0 font-sans text-caption text-text-muted"
          >
            {t('admin:announcements.breadcrumbList')}
          </button>
          <span>/</span>
          <span className="text-text-primary font-medium">
            {t('admin:announcements.breadcrumbNew')}
          </span>
        </nav>
        <p className="mt-1 text-body-sm text-text-muted">
          {t('admin:announcements.createPageSubtitle')}
        </p>
      </div>

      {/* Form card */}
      <div className="bg-card rounded-card border border-border shadow-card p-6">
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-5" noValidate>
          <InputField
            label={t('admin:announcements.fieldTitle')}
            placeholder={t('admin:announcements.fieldTitlePlaceholder')}
            error={errors.title?.message}
            {...register('title')}
          />

          {/* Textarea — mirrors InputField styling exactly */}
          <div className="flex flex-col gap-form-label-gap">
            <label className="text-label text-text-primary font-sans">
              {t('admin:announcements.fieldContent')}{' '}
              <span className="text-danger">*</span>
            </label>
            <textarea
              rows={6}
              placeholder={t('admin:announcements.fieldContentPlaceholder')}
              {...register('content')}
              className={[
                'w-full resize-y rounded-control border px-[14px] py-2.5 text-sm font-sans',
                'bg-surface text-text-primary placeholder:text-text-placeholder',
                'focus:outline-none focus:shadow-focus transition-colors duration-150',
                errors.content
                  ? 'border-danger focus:border-danger'
                  : 'border-border focus:border-primary',
              ].join(' ')}
            />
            {errors.content && (
              <span className="text-body-sm text-danger font-sans">{errors.content.message}</span>
            )}
          </div>

          <InputField
            label={t('admin:announcements.fieldCompany')}
            placeholder={t('admin:announcements.fieldCompanyPlaceholder')}
            error={errors.companyName?.message}
            {...register('companyName')}
          />

          {/* Date input — mirrors InputField styling */}
          <div className="flex flex-col gap-form-label-gap">
            <label className="text-label text-text-primary font-sans">
              {t('admin:announcements.fieldDeadline')}
            </label>
            <input
              type="date"
              {...register('applicationDeadline')}
              className={[
                'h-11 w-full rounded-control border px-[14px] text-sm font-sans',
                'bg-surface text-text-primary',
                'focus:outline-none focus:shadow-focus transition-colors duration-150',
                errors.applicationDeadline
                  ? 'border-danger focus:border-danger'
                  : 'border-border focus:border-primary',
              ].join(' ')}
            />
            {errors.applicationDeadline && (
              <span className="text-body-sm text-danger font-sans">
                {errors.applicationDeadline.message}
              </span>
            )}
          </div>

          {serverError && (
            <div className="rounded-control border border-danger-border bg-danger-subtle px-4 py-3 text-body text-danger-fg">
              {serverError}
            </div>
          )}

          <div className="flex items-center gap-3 pt-2">
            <Button type="submit" variant="primary" loading={isSubmitting}>
              {t('admin:announcements.publishBtn')}
            </Button>
            <Button
              type="button"
              variant="secondary"
              onClick={() => navigate('/admin/advertisements')}
            >
              {t('admin:announcements.cancelBtn')}
            </Button>
          </div>
        </form>
      </div>
    </div>
  );
}
