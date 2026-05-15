import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { useTranslation } from 'react-i18next';
import { useMutation } from '@tanstack/react-query';
import { Button } from '../../../components/Button';
import { InputField } from '../../../components/InputField';
import { updateSurvey } from '../services/surveyApi';
import type { SurveyDetail } from '../types/survey';

const schema = z.object({
  academicPeriodId: z.number().int().positive(),
  title: z.string().min(1),
  description: z.string().optional(),
  responseEditDeadline: z.string().optional(),
});

type FormData = z.infer<typeof schema>;

interface SurveyBasicsFormProps {
  survey: SurveyDetail;
  onUpdated: () => void;
}

export function SurveyBasicsForm({ survey, onUpdated }: SurveyBasicsFormProps) {
  const { t } = useTranslation('survey');

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isDirty },
  } = useForm<FormData>({
    resolver: zodResolver(schema),
    defaultValues: {
      academicPeriodId: survey.academicPeriodId,
      title: survey.title,
      description: survey.description ?? '',
      responseEditDeadline: survey.responseEditDeadline ?? '',
    },
  });

  useEffect(() => {
    reset({
      academicPeriodId: survey.academicPeriodId,
      title: survey.title,
      description: survey.description ?? '',
      responseEditDeadline: survey.responseEditDeadline ?? '',
    });
  }, [
    reset,
    survey.academicPeriodId,
    survey.description,
    survey.id,
    survey.responseEditDeadline,
    survey.title,
  ]);

  const mutation = useMutation({
    mutationFn: (data: FormData) =>
      updateSurvey(survey.id, {
        title: data.title,
        description: data.description,
        responseEditDeadline: data.responseEditDeadline || null,
        active: survey.active,
      }),
    onSuccess: updated => {
      onUpdated();
      reset({
        academicPeriodId: updated.academicPeriodId,
        title: updated.title,
        description: updated.description ?? '',
        responseEditDeadline: updated.responseEditDeadline ?? '',
      });
    },
  });

  return (
    <form onSubmit={handleSubmit(d => mutation.mutate(d))} noValidate className="space-y-4">
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <InputField
          label={t('admin.create.periodLabel')}
          type="number"
          min={1}
          error={errors.academicPeriodId?.message}
          {...register('academicPeriodId', { valueAsNumber: true })}
        />
        <InputField
          label={t('admin.create.titleLabel')}
          type="text"
          error={errors.title?.message}
          {...register('title')}
        />
        <InputField
          label={t('admin.create.responseEditDeadlineLabel')}
          type="date"
          error={errors.responseEditDeadline?.message}
          {...register('responseEditDeadline')}
        />
      </div>

      <div className="flex flex-col gap-form-label-gap">
        <label className="text-label text-text-primary font-sans">
          {t('admin.create.descriptionLabel')}
        </label>
        <textarea
          rows={2}
          className="w-full px-[14px] py-3 rounded-control border border-border bg-surface text-text-primary text-sm font-sans focus:outline-none focus:border-primary focus:shadow-focus transition-colors duration-150 resize-none"
          {...register('description')}
        />
      </div>

      {mutation.isError && (
        <p className="text-sm text-danger">{(mutation.error as Error).message}</p>
      )}

      <div className="flex justify-end">
        <Button type="submit" disabled={!isDirty} loading={mutation.isPending}>
          {t('admin.builder.saveBasics')}
        </Button>
      </div>
    </form>
  );
}
