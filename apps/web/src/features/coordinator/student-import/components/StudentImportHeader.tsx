import { useTranslation } from 'react-i18next';
import { UserPlus } from 'lucide-react';
import { Button } from '../../../../components/Button';

// ── Props ──────────────────────────────────────────────────────────────────────

export type ViewerRole = 'ADMIN' | 'COORDINATOR';

interface StudentImportHeaderProps {
    viewerRole: ViewerRole;
    onAddNewUser: () => void;
}

// ── Derived data ───────────────────────────────────────────────────────────────

// ── Component ──────────────────────────────────────────────────────────────────

export function StudentImportHeader({ viewerRole, onAddNewUser }: StudentImportHeaderProps) {
    const { t } = useTranslation('studentImport');

    const isAdmin = viewerRole === 'ADMIN';
    const buttonLabel = isAdmin ? t('adminAddNewUser') : t('addNewUser');

    return (
        <div className="flex items-start justify-between gap-4">
            <div>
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
