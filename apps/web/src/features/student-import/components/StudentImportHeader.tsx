import { useTranslation } from 'react-i18next';
import { UserPlus } from 'lucide-react';
import { Button } from '../../../components/Button';
import type { UserManagementRole } from '../types/studentImport';

// ── Props ──────────────────────────────────────────────────────────────────────

export type ViewerRole = 'ADMIN' | 'COORDINATOR';

interface StudentImportHeaderProps {
    viewerRole: ViewerRole;
    onAddNewUser: () => void;
}

// ── Derived data ───────────────────────────────────────────────────────────────

export const ALL_ROLES: UserManagementRole[] = [
    'STUDENT',
    'COORDINATOR',
    'ADMIN',
    'TEACHING_ASSISTANT',
    'SUPERVISOR',
];

export const STUDENT_ONLY_ROLES: UserManagementRole[] = ['STUDENT'];

// ── Component ──────────────────────────────────────────────────────────────────

export function StudentImportHeader({ viewerRole, onAddNewUser }: StudentImportHeaderProps) {
    const { t } = useTranslation('studentImport');

    const isAdmin = viewerRole === 'ADMIN';
    const title = isAdmin ? t('adminTitle') : t('title');
    const subtitle = isAdmin ? t('adminSubtitle') : t('subtitle');
    const buttonLabel = isAdmin ? t('adminAddNewUser') : t('addNewUser');

    return (
        <div className="flex items-start justify-between gap-4">
            <div>
                <h1 className="text-h1 text-text-primary">{title}</h1>
                <p className="mt-1 text-body-sm text-text-secondary">{subtitle}</p>
            </div>

            <Button
                id="add-new-user-btn"
                type="button"
                variant="primary"
                onClick={onAddNewUser}
                className="shrink-0 flex items-center gap-2"
            >
                <UserPlus size={16} strokeWidth={2} />
                {buttonLabel}
            </Button>
        </div>
    );
}
