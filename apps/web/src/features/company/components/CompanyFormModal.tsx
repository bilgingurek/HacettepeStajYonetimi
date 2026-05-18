import { useEffect, useState } from 'react';
import { useForm, useWatch } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { ChevronDown, X } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { InputField } from '../../../components/InputField';
import { Button } from '../../../components/Button';
import { createCompanySector, getCompanySectors } from '../api';
import { mergeDefaultCompanySectors } from '../sectors';
import type { CompanyDTO } from '../types';

const OTHER_SECTOR_VALUE = '__OTHER__';

const optionalText = z
  .string()
  .trim()
  .transform((value) => (value === '' ? undefined : value))
  .optional();

const schema = z.object({
  name: z.string().trim().min(1, 'required').max(150, 'maxLength'),
  sector: z
    .string()
    .transform((value) => (value === '' ? undefined : value))
    .optional(),
  customSector: optionalText,
  description: optionalText,
  website: z
    .string()
    .trim()
    .max(255, 'maxLength')
    .transform((value) => (value === '' ? undefined : value))
    .optional(),
  address: optionalText,
});

type FormValues = z.infer<typeof schema>;
type SubmitValues = Omit<FormValues, 'customSector'>;

interface CompanyFormModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (values: SubmitValues) => void;
  isLoading: boolean;
  serverError?: string | null;
  initial?: CompanyDTO | null;
}

export function CompanyFormModal({
  isOpen,
  onClose,
  onSubmit,
  isLoading,
  serverError,
  initial,
}: CompanyFormModalProps) {
  const { t } = useTranslation('companies');
  const queryClient = useQueryClient();
  const isEdit = !!initial;
  const [sectorError, setSectorError] = useState<string | null>(null);

  const { data: sectors = [] } = useQuery({
    queryKey: ['company-sectors'],
    queryFn: getCompanySectors,
    enabled: isOpen,
  });

  const {
    register,
    handleSubmit,
    reset,
    setValue,
    control,
    formState: { errors },
  } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      name: '',
      sector: '',
      customSector: '',
      description: '',
      website: '',
      address: '',
    },
  });

  const selectedSector = useWatch({ control, name: 'sector' });
  const isCustomSector = selectedSector === OTHER_SECTOR_VALUE;

  function invalidateSectors() {
    queryClient.invalidateQueries({ queryKey: ['company-sectors'] });
    queryClient.invalidateQueries({ queryKey: ['company-sectors-all'] });
    queryClient.invalidateQueries({ queryKey: ['admin-companies'] });
    queryClient.invalidateQueries({ queryKey: ['coordinator-companies'] });
  }

  const createSectorMutation = useMutation({
    mutationFn: createCompanySector,
    onSuccess: () => {
      invalidateSectors();
    },
  });

  function fieldError(message?: string) {
    if (!message) return undefined;
    if (message === 'required') return t('form.required');
    return t(`form.errors.${message}`, { defaultValue: t('form.errors.invalid') });
  }

  useEffect(() => {
    if (isOpen) {
      reset({
        name: initial?.name ?? '',
        sector: initial?.sector ?? '',
        customSector: '',
        description: initial?.description ?? '',
        website: initial?.website ?? '',
        address: initial?.address ?? '',
      });
    }
  }, [isOpen, initial, reset]);

  const baseSectorOptions = mergeDefaultCompanySectors(sectors);
  const sectorOptions = !initial?.sector || baseSectorOptions.some((sector) => sector.code === initial.sector)
    ? baseSectorOptions
    : [
      ...baseSectorOptions,
      {
        id: -1,
        code: initial.sector,
        name: t(`sector.${initial.sector}`, { defaultValue: initial.sector }),
        active: true,
      },
    ];

  async function handleFormSubmit(values: FormValues) {
    setSectorError(null);
    const { customSector: customSectorValue, ...companyValues } = values;

    if (values.sector !== OTHER_SECTOR_VALUE) {
      onSubmit(companyValues);
      return;
    }

    const name = customSectorValue?.trim() ?? '';
    if (!name) {
      setSectorError('sectorNameRequired');
      return;
    }

    let sectorValue = name;
    try {
      const sector = await createSectorMutation.mutateAsync({ name });
      sectorValue = sector.code;
    } catch {
      // The company API accepts free-text sectors, so sector catalog failures should not block saving.
    }
    setSectorError(null);
    onSubmit({ ...companyValues, sector: sectorValue });
  }

  if (!isOpen) return null;

  function handleClose() {
    setSectorError(null);
    onClose();
  }

  return (
    <>
      <div
        className="fixed inset-0 z-[100] bg-black/40 backdrop-blur-sm animate-in fade-in duration-200"
        onClick={handleClose}
        aria-hidden="true"
      />

      <div
        role="dialog"
        aria-modal="true"
        className={[
          'fixed left-1/2 top-1/2 z-[101] -translate-x-1/2 -translate-y-1/2',
          'w-full max-w-lg rounded-card border border-border bg-surface shadow-xl overflow-hidden',
          'animate-in zoom-in-95 fade-in duration-200',
        ].join(' ')}
      >
        <div className="flex items-center justify-between px-6 py-4 border-b border-border">
          <h2 className="text-h3 text-text-primary">
            {isEdit ? t('form.editTitle') : t('form.createTitle')}
          </h2>
          <button
            type="button"
            onClick={handleClose}
            className="text-text-muted hover:text-text-primary transition-colors"
            aria-label={t('form.close')}
          >
            <X size={18} />
          </button>
        </div>

        <form onSubmit={handleSubmit(handleFormSubmit)} noValidate>
          <div className="px-6 py-5 space-y-4">
            <InputField
              label={t('form.name')}
              placeholder={t('form.namePlaceholder')}
              error={fieldError(errors.name?.message)}
              {...register('name')}
            />

            <div className="flex flex-col gap-form-label-gap">
              <label className="text-label text-text-primary font-sans">
                {t('form.sector')}
              </label>
              <div className="relative">
                <select
                  className={[
                    'h-11 w-full appearance-none rounded-control border bg-surface py-0 pl-[14px] pr-11 text-sm text-text-primary',
                    'cursor-pointer font-sans outline-none transition-colors duration-150',
                    'focus:ring-2 focus:ring-primary/15',
                    errors.sector || sectorError ? 'border-danger focus:ring-danger/15' : 'border-border focus:border-primary',
                  ].join(' ')}
                  {...register('sector', {
                    onChange: () => {
                      setValue('customSector', '');
                      setSectorError(null);
                    },
                  })}
                >
                  <option value="">{t('form.sectorPlaceholder')}</option>
                  {sectorOptions.map((sector) => (
                    <option key={sector.code} value={sector.code}>
                      {sector.name}
                    </option>
                  ))}
                  <option value={OTHER_SECTOR_VALUE}>{t('form.otherSector')}</option>
                </select>
                <ChevronDown
                  size={16}
                  className="pointer-events-none absolute right-3 top-1/2 -translate-y-1/2 text-text-muted"
                />
              </div>

              {isCustomSector && (
                <div className="relative">
                  <input
                    type="text"
                    placeholder={t('form.otherSectorPlaceholder')}
                    className="h-11 w-full rounded-control border border-border bg-surface pl-[14px] pr-11 text-sm text-text-primary outline-none transition-colors focus:border-primary focus:shadow-focus"
                    autoFocus
                    {...register('customSector', {
                      onChange: () => setSectorError(null),
                    })}
                  />
                  <button
                    type="button"
                    onClick={() => {
                      setValue('customSector', '');
                      setSectorError(null);
                      setValue('sector', '');
                    }}
                    className="absolute right-2 top-1/2 inline-flex h-7 w-7 -translate-y-1/2 items-center justify-center rounded-control text-text-muted transition-colors hover:bg-card-hover hover:text-text-primary"
                    aria-label={t('form.clearOtherSector')}
                  >
                    <X size={15} />
                  </button>
                </div>
              )}

              {(errors.sector || sectorError) && (
                <span className="text-caption text-danger">
                  {fieldError(errors.sector?.message) ??
                    t(`form.errors.${sectorError}`, { defaultValue: t('form.errors.serverError') })}
                </span>
              )}
            </div>

            <div className="flex flex-col gap-form-label-gap">
              <label className="text-label text-text-primary font-sans">
                {t('form.description')}
              </label>
              <textarea
                rows={3}
                placeholder={t('form.descriptionPlaceholder')}
                className={[
                  'w-full rounded-control border bg-surface text-text-primary text-sm font-sans px-[14px] py-2.5',
                  'focus:outline-none focus:shadow-focus transition-colors duration-150 resize-none',
                  'border-border focus:border-primary',
                ].join(' ')}
                {...register('description')}
              />
            </div>

            <InputField
              label={t('form.website')}
              placeholder={t('form.websitePlaceholder')}
              type="url"
              error={fieldError(errors.website?.message)}
              {...register('website')}
            />

            <InputField
              label={t('form.address')}
              placeholder={t('form.addressPlaceholder')}
              error={fieldError(errors.address?.message)}
              {...register('address')}
            />

            {serverError && (
              <p className="text-body-sm text-danger">
                {t(`form.errors.${serverError}`, { defaultValue: t('form.errors.serverError') })}
              </p>
            )}
          </div>

          <div className="flex justify-end gap-3 px-6 py-4 border-t border-border bg-surface">
            <Button type="button" variant="secondary" onClick={handleClose} disabled={isLoading || createSectorMutation.isPending}>
              {t('form.cancel')}
            </Button>
            <Button type="submit" loading={isLoading || createSectorMutation.isPending}>
              {isEdit ? t('form.save') : t('form.create')}
            </Button>
          </div>
        </form>
      </div>
    </>
  );
}
