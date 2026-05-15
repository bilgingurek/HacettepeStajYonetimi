import { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { User, Mail, Shield, CheckCircle, AlertCircle, Loader2 } from 'lucide-react';

import { useAuth } from '../auth/useAuth';
import { getMyProfile, updateMyProfile } from './profileApi';
import type { ProfileResponse } from './profileApi';
import { InputField } from '../../components/InputField';
import { Button } from '../../components/Button';

type SaveState = 'idle' | 'saving' | 'success' | 'error';

// ── Helpers ───────────────────────────────────────────────────────────────────

function InfoRow({ icon, label, value }: { icon: React.ReactNode; label: string; value: string }) {
    return (
        <div className="flex items-start gap-3 rounded-control border border-border bg-surface px-4 py-3">
            <span className="mt-0.5 shrink-0 text-text-muted">{icon}</span>
            <div className="min-w-0">
                <p className="text-caption text-text-muted">{label}</p>
                <p className="truncate text-body-sm text-text-primary">{value}</p>
            </div>
        </div>
    );
}

// ── Role-specific profile section ─────────────────────────────────────────────

function RoleProfileSection({ profile }: { profile: ProfileResponse }) {
    const { t } = useTranslation('profile');
    const { studentProfile, coordinatorProfile, supervisorProfile, teachingAssistantProfile } = profile;

    if (studentProfile) {
        return (
            <div className="space-y-3">
                <p className="text-label text-text-primary">{t('studentInfo')}</p>
                <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
                    <InfoRow icon={<User size={14} />} label={t('studentNumber')} value={studentProfile.studentNumber} />
                    <InfoRow icon={<User size={14} />} label={t('department')} value={studentProfile.department} />
                    <InfoRow icon={<User size={14} />} label={t('classYear')} value={String(studentProfile.classYear)} />
                    {studentProfile.programType && (
                        <InfoRow icon={<User size={14} />} label={t('programType')} value={studentProfile.programType} />
                    )}
                    <InfoRow
                        icon={<User size={14} />}
                        label={t('internshipEligibility')}
                        value={studentProfile.mandatoryInternshipEligibilityStatus}
                    />
                </div>
            </div>
        );
    }

    const deptProfile = coordinatorProfile ?? supervisorProfile ?? teachingAssistantProfile;
    if (deptProfile) {
        return (
            <div className="space-y-3">
                <p className="text-label text-text-primary">{t('departmentInfo')}</p>
                {deptProfile.department && (
                    <InfoRow icon={<User size={14} />} label={t('department')} value={deptProfile.department} />
                )}
                <InfoRow icon={<Shield size={14} />} label={t('profileStatus')} value={deptProfile.profileStatus} />
            </div>
        );
    }

    return null;
}

// ── Page ──────────────────────────────────────────────────────────────────────

export function ProfilePage() {
    const { t } = useTranslation('profile');
    const { t: tc } = useTranslation('common');
    const { token } = useAuth();

    const [profile, setProfile] = useState<ProfileResponse | null>(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    // Edit form state
    const [firstName, setFirstName] = useState('');
    const [lastName, setLastName] = useState('');
    const [firstNameError, setFirstNameError] = useState('');
    const [lastNameError, setLastNameError] = useState('');
    const [saveState, setSaveState] = useState<SaveState>('idle');
    const [saveError, setSaveError] = useState('');

    useEffect(() => {
        if (!token) return;
        setLoading(true);
        getMyProfile(token)
            .then((data) => {
                setProfile(data);
                setFirstName(data.firstName);
                setLastName(data.lastName);
            })
            .catch(() => setError(t('loadError')))
            .finally(() => setLoading(false));
    }, [token, t]);

    const isDirty = profile
        ? firstName.trim() !== profile.firstName || lastName.trim() !== profile.lastName
        : false;

    const handleSave = async () => {
        let valid = true;
        setFirstNameError('');
        setLastNameError('');

        if (!firstName.trim()) {
            setFirstNameError(t('validation.firstNameRequired'));
            valid = false;
        }
        if (!lastName.trim()) {
            setLastNameError(t('validation.lastNameRequired'));
            valid = false;
        }
        if (!valid || !token) return;

        setSaveState('saving');
        setSaveError('');
        try {
            const updated = await updateMyProfile(token, { firstName: firstName.trim(), lastName: lastName.trim() });
            setProfile(updated);
            setFirstName(updated.firstName);
            setLastName(updated.lastName);
            setSaveState('success');
            setTimeout(() => setSaveState('idle'), 3000);
        } catch (err: unknown) {
            setSaveError(err instanceof Error ? err.message : t('saveError'));
            setSaveState('error');
        }
    };

    // ── Loading ───────────────────────────────────────────────────────────────
    if (loading) {
        return (
            <div className="flex items-center justify-center py-20">
                <Loader2 size={28} className="animate-spin text-text-muted" />
            </div>
        );
    }

    // ── Error ─────────────────────────────────────────────────────────────────
    if (error || !profile) {
        return (
            <div className="flex items-start gap-3 rounded-card border border-danger-subtle bg-danger-subtle p-4">
                <AlertCircle size={16} className="mt-0.5 shrink-0 text-danger" />
                <p className="text-body-sm text-danger">{error ?? t('unavailable')}</p>
            </div>
        );
    }

    // ── Profile ───────────────────────────────────────────────────────────────
    return (
        <div className="mx-auto max-w-2xl space-y-6">
            {/* Header */}
            <div>
                <h1 className="text-h3 text-text-primary">{tc('profile')}</h1>
                <p className="mt-1 text-body-sm text-text-secondary">{t('subtitle')}</p>
            </div>

            {/* Account info — read-only */}
            <div className="rounded-card border border-border bg-card p-5">
                <p className="mb-3 text-label text-text-primary">{t('accountInfo')}</p>
                <div className="space-y-2">
                    <InfoRow icon={<Mail size={14} />} label={t('email')} value={profile.email} />
                    <InfoRow icon={<Shield size={14} />} label={t('accountStatus')} value={profile.accountStatus} />
                    <InfoRow
                        icon={<User size={14} />}
                        label={t('role')}
                        value={profile.roles.map((r) => t(`roles.${r}`, r)).join(', ')}
                    />
                </div>
            </div>

            {/* Role-specific read-only profile fields */}
            {(profile.studentProfile ||
                profile.coordinatorProfile ||
                profile.supervisorProfile ||
                profile.teachingAssistantProfile) && (
                <div className="rounded-card border border-border bg-card p-5">
                    <RoleProfileSection profile={profile} />
                </div>
            )}

            {/* Editable fields */}
            <div className="rounded-card border border-border bg-card p-5">
                <p className="mb-3 text-label text-text-primary">{t('personalInfo')}</p>
                <div className="space-y-4">
                    <div className="grid grid-cols-2 gap-4">
                        <InputField
                            id="profile-first-name"
                            label={t('firstName')}
                            value={firstName}
                            onChange={(e) => { setFirstName(e.target.value); setSaveState('idle'); }}
                            error={firstNameError || undefined}
                        />
                        <InputField
                            id="profile-last-name"
                            label={t('lastName')}
                            value={lastName}
                            onChange={(e) => { setLastName(e.target.value); setSaveState('idle'); }}
                            error={lastNameError || undefined}
                        />
                    </div>

                    {/* Save feedback */}
                    {saveState === 'success' && (
                        <div className="flex items-center gap-2 text-success">
                            <CheckCircle size={14} />
                            <span className="text-body-sm">{t('saveSuccess')}</span>
                        </div>
                    )}
                    {saveState === 'error' && saveError && (
                        <div className="flex items-start gap-2 text-danger">
                            <AlertCircle size={14} className="mt-0.5 shrink-0" />
                            <span className="text-body-sm">{saveError}</span>
                        </div>
                    )}

                    <Button
                        id="profile-save-btn"
                        type="button"
                        variant="primary"
                        onClick={handleSave}
                        loading={saveState === 'saving'}
                        disabled={!isDirty || saveState === 'saving'}
                    >
                        {tc('save')}
                    </Button>
                </div>
            </div>
        </div>
    );
}
