import { useTranslation } from 'react-i18next';
import type { UserManagementRole } from '../types/studentImport';
import { InputField } from '../../../../components/InputField';
import { SelectField } from '../../../../components/SelectField';
import { AlertCircle } from 'lucide-react';

interface RoleSpecificFieldsProps {
    role: UserManagementRole | '';
    register: (name: string, options?: object) => object;
    errors: Record<string, { message?: string }>;
}

const PROGRAM_TYPE_OPTIONS = ['NORMAL', 'DOUBLE_MAJOR', 'MINOR'] as const;
const ELIGIBILITY_OPTIONS = ['ELIGIBLE', 'NOT_ELIGIBLE', 'BLOCKED'] as const;

export function RoleSpecificFields({ role, register, errors }: RoleSpecificFieldsProps) {
    const { t } = useTranslation('studentImport');

    if (!role || role === 'ADMIN') return null;

    if (role === 'SUPERVISOR') {
        return (
            <div className="flex items-start gap-3 rounded-card border border-warning-subtle bg-warning-subtle p-4">
                <AlertCircle size={18} className="mt-0.5 shrink-0 text-warning" strokeWidth={2} />
                <p className="text-body-sm text-text-secondary">
                    {t('form.supervisorUnsupported')}
                </p>
            </div>
        );
    }

    return (
        <div className="space-y-4">
            {(role === 'COORDINATOR' || role === 'TEACHING_ASSISTANT') && (
                <InputField
                    label={t('form.department')}
                    placeholder={t('form.departmentPlaceholder')}
                    error={errors['department']?.message ? t(errors['department'].message) : undefined}
                    {...register('department')}
                />
            )}

            {role === 'STUDENT' && (
                <>
                    <InputField
                        label={t('form.studentNumber')}
                        placeholder={t('form.studentNumberPlaceholder')}
                        error={errors['studentNumber']?.message ? t(errors['studentNumber'].message) : undefined}
                        {...register('studentNumber')}
                    />
                    <InputField
                        label={t('form.department')}
                        placeholder={t('form.departmentPlaceholder')}
                        error={errors['department']?.message ? t(errors['department'].message) : undefined}
                        {...register('department')}
                    />
                    <InputField
                        label={t('form.classYear')}
                        placeholder={t('form.classYearPlaceholder')}
                        type="number"
                        min={1}
                        max={6}
                        error={errors['classYear']?.message ? t(errors['classYear'].message) : undefined}
                        {...register('classYear')}
                    />

                    <SelectField
                        label={t('form.programType')}
                        error={errors['programType']?.message ? t(errors['programType'].message) : undefined}
                        {...register('programType')}
                    >
                        <option value="">{t('form.programTypePlaceholder')}</option>
                        {PROGRAM_TYPE_OPTIONS.map((pt) => (
                            <option key={pt} value={pt}>
                                {t(`form.programTypes.${pt}`)}
                            </option>
                        ))}
                    </SelectField>

                    <SelectField
                        label={t('form.mandatoryInternshipEligibilityStatus')}
                        error={
                            errors['mandatoryInternshipEligibilityStatus']?.message
                                ? t(errors['mandatoryInternshipEligibilityStatus'].message)
                                : undefined
                        }
                        {...register('mandatoryInternshipEligibilityStatus')}
                    >
                        <option value="">{t('form.eligibilityPlaceholder')}</option>
                        {ELIGIBILITY_OPTIONS.map((status) => (
                            <option key={status} value={status}>
                                {t(`form.eligibilityStatuses.${status}`)}
                            </option>
                        ))}
                    </SelectField>
                </>
            )}
        </div>
    );
}
