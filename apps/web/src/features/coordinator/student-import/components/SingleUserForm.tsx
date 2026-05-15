import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { useTranslation } from 'react-i18next';
import { CheckCircle, AlertCircle } from 'lucide-react';

import { singleUserSchema } from '../validation/studentImportSchemas';
import type { SingleUserSchemaType } from '../validation/studentImportSchemas';
import type { UserManagementRole } from '../types/studentImport';
import { createUser } from '../services/studentImportApi';
import { useAuth } from '../../../../features/auth/useAuth';
import { InputField } from '../../../../components/InputField';
import { SelectField } from '../../../../components/SelectField';
import { Button } from '../../../../components/Button';
import { RoleSpecificFields } from './RoleSpecificFields';

// ── Props ──────────────────────────────────────────────────────────────────────

interface SingleUserFormProps {
    /** Restricts which roles are available in the role selector.
     *  Coordinator passes ['STUDENT']; Admin passes all five roles. */
    allowedRoles: UserManagementRole[];
    onSuccess?: () => void;
}

// ── Role display order ─────────────────────────────────────────────────────────

const ALL_ROLES: UserManagementRole[] = [
    'STUDENT',
    'COORDINATOR',
    'ADMIN',
    'TEACHING_ASSISTANT',
    'SUPERVISOR',
];

type FormStatus = 'idle' | 'loading' | 'success' | 'error';

// ── Component ──────────────────────────────────────────────────────────────────

export function SingleUserForm({ allowedRoles, onSuccess }: SingleUserFormProps) {
    const { t } = useTranslation('studentImport');
    const { token } = useAuth();
    const [status, setStatus] = useState<FormStatus>('idle');
    const [errorMessage, setErrorMessage] = useState<string>('');

    // If coordinator (only STUDENT allowed), pre-select it so field can be hidden.
    const isStudentOnly = allowedRoles.length === 1 && allowedRoles[0] === 'STUDENT';
    const visibleRoles = ALL_ROLES.filter((r) => allowedRoles.includes(r));

    const {
        register,
        handleSubmit,
        watch,
        reset,
        formState: { errors, isValid },
    } = useForm<SingleUserSchemaType>({
        resolver: zodResolver(singleUserSchema),
        mode: 'onTouched',
        defaultValues: {
            firstName: '',
            lastName: '',
            email: '',
            role: isStudentOnly ? 'STUDENT' : '',
            studentNumber: '',
            department: '',
            classYear: '',
            programType: '',
            mandatoryInternshipEligibilityStatus: '',
        },
    });

    const selectedRole = watch('role') as UserManagementRole | '';

    const onSubmit = async (data: SingleUserSchemaType) => {
        setStatus('loading');
        setErrorMessage('');

        try {
            await createUser(
                {
                    firstName: data.firstName,
                    lastName: data.lastName,
                    email: data.email,
                    role: data.role as UserManagementRole,
                    studentFields:
                        data.role === 'STUDENT'
                            ? {
                                  studentNumber: data.studentNumber ?? '',
                                  department: data.department ?? '',
                                  classYear: Number(data.classYear),
                                  programType: data.programType as 'NORMAL' | 'DOUBLE_MAJOR' | 'MINOR',
                                  mandatoryInternshipEligibilityStatus:
                                      data.mandatoryInternshipEligibilityStatus as
                                          | 'ELIGIBLE'
                                          | 'NOT_ELIGIBLE'
                                          | 'BLOCKED',
                              }
                            : undefined,
                    coordinatorFields:
                        data.role === 'COORDINATOR'
                            ? { department: data.department ?? '' }
                            : undefined,
                    teachingAssistantFields:
                        data.role === 'TEACHING_ASSISTANT'
                            ? { department: data.department ?? '' }
                            : undefined,
                    // SUPERVISOR: department is passed via coordinatorFields which maps
                    // to the top-level `department` field in CreateGenericUserApiRequest
                    ...(data.role === 'SUPERVISOR' && data.department
                        ? { coordinatorFields: { department: data.department } }
                        : {}),
                },
                token ?? ''
            );

            setStatus('success');
            reset();
            onSuccess?.();
        } catch (err: unknown) {
            const msg = err instanceof Error ? err.message : 'serverError';
            setStatus('error');
            if (msg === 'adminNotAllowed') {
                setErrorMessage(t('form.adminNotAllowed'));
            } else if (msg.toLowerCase().includes('already exists') || msg.toLowerCase().includes('already in use')) {
                setErrorMessage(msg);
            } else {
                setErrorMessage(t('form.errorTitle'));
            }
        }
    };

    // ── Success screen ─────────────────────────────────────────────────────────
    if (status === 'success') {
        return (
            <div className="flex flex-col items-center gap-4 py-8 text-center">
                <CheckCircle size={44} className="text-success" strokeWidth={1.5} />
                <div>
                    <p className="text-h4 text-text-primary">{t('form.successTitle')}</p>
                    <p className="mt-1 text-body-sm text-text-secondary">{t('form.successDesc')}</p>
                </div>
                <Button type="button" variant="secondary" onClick={() => setStatus('idle')}>
                    {isStudentOnly ? t('addNewUser') : t('adminAddNewUser')}
                </Button>
            </div>
        );
    }

    // ── Form ───────────────────────────────────────────────────────────────────
    return (
        <form
            id="single-user-form"
            onSubmit={handleSubmit(onSubmit)}
            className="flex flex-col gap-form-field-gap"
            noValidate
        >
            <div className="grid grid-cols-2 gap-4">
                <InputField
                    label={t('form.firstName')}
                    placeholder={t('form.firstNamePlaceholder')}
                    autoComplete="given-name"
                    error={errors.firstName?.message ? t(errors.firstName.message) : undefined}
                    {...register('firstName')}
                />
                <InputField
                    label={t('form.lastName')}
                    placeholder={t('form.lastNamePlaceholder')}
                    autoComplete="family-name"
                    error={errors.lastName?.message ? t(errors.lastName.message) : undefined}
                    {...register('lastName')}
                />
            </div>

            <InputField
                label={t('form.email')}
                type="email"
                placeholder={t('form.emailPlaceholder')}
                autoComplete="email"
                error={errors.email?.message ? t(errors.email.message) : undefined}
                {...register('email')}
            />

            {/* Role selector — hidden for coordinator (student-only, pre-selected) */}
            {!isStudentOnly && (
                <SelectField
                    id="user-role-select"
                    label={t('form.role')}
                    error={errors.role?.message ? t(errors.role.message) : undefined}
                    {...register('role')}
                >
                    <option value="">{t('form.rolePlaceholder')}</option>
                    {visibleRoles.map((r) => (
                        <option key={r} value={r}>
                            {t(`form.roles.${r}`)}
                        </option>
                    ))}
                </SelectField>
            )}

            <RoleSpecificFields
                role={isStudentOnly ? 'STUDENT' : selectedRole}
                register={(name, opts) => register(name as keyof SingleUserSchemaType, opts)}
                errors={errors as Record<string, { message?: string }>}
            />

            {status === 'error' && errorMessage && (
                <div className="flex items-start gap-3 rounded-card border border-danger-subtle bg-danger-subtle p-4">
                    <AlertCircle size={16} className="mt-0.5 shrink-0 text-danger" strokeWidth={2} />
                    <p className="text-body-sm text-danger">{errorMessage}</p>
                </div>
            )}

            <Button
                type="submit"
                variant="primary"
                fullWidth
                loading={status === 'loading'}
                disabled={status === 'loading' || !isValid}
                id="single-user-submit-btn"
            >
                {status === 'loading' ? t('form.submitting') : t('form.submit')}
            </Button>
        </form>
    );
}
