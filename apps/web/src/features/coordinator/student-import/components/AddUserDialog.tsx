import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { X, UserPlus, FileSpreadsheet } from 'lucide-react';

import { SingleUserForm } from './SingleUserForm';
import { BulkUserUploadPanel } from './BulkUserUploadPanel';
import type { UserManagementRole } from '../types/studentImport';

type DialogStep = 'choose' | 'single' | 'bulk';

interface AddUserDialogProps {
    isOpen: boolean;
    onClose: () => void;
    /** Roles the form should offer — coordinator receives ['STUDENT'], admin all five. */
    allowedRoles: UserManagementRole[];
    isAdmin: boolean;
    onSuccess?: () => void;
}

export function AddUserDialog({ isOpen, onClose, allowedRoles, isAdmin, onSuccess }: AddUserDialogProps) {
    const { t } = useTranslation('studentImport');
    const [step, setStep] = useState<DialogStep>('choose');

    if (!isOpen) return null;

    const handleClose = () => {
        setStep('choose');
        onClose();
    };

    const handleSuccess = () => {
        setStep('choose');
        if (onSuccess) onSuccess();
        else onClose();
    };

    const chooseMethod = isAdmin ? t('adminChooseMethod') : t('chooseMethod');
    const chooseSubtitle = isAdmin ? t('adminChooseMethodSubtitle') : t('chooseMethodSubtitle');
    const singleLabel = isAdmin ? t('adminAddSingleUser') : t('addSingleUser');
    const singleDesc = isAdmin ? t('adminAddSingleUserDesc') : t('addSingleUserDesc');
    const formTitle = isAdmin ? t('form.adminTitle') : t('form.title');

    return (
        <>
            {/* Backdrop */}
            <div
                className="fixed inset-0 z-40 bg-black/40 backdrop-blur-sm"
                onClick={handleClose}
                aria-hidden="true"
            />

            {/* Panel */}
            <div
                role="dialog"
                aria-modal="true"
                aria-labelledby="add-user-dialog-title"
                className={[
                    'fixed left-1/2 top-1/2 z-50 -translate-x-1/2 -translate-y-1/2',
                    'w-full max-w-xl rounded-card border border-border bg-surface shadow-lg',
                    'max-h-[90vh] overflow-y-auto',
                ].join(' ')}
            >
                {/* Header */}
                <div className="flex items-center justify-between border-b border-border px-6 py-4">
                    <div>
                        <h2 id="add-user-dialog-title" className="text-h4 text-text-primary">
                            {step === 'choose' ? chooseMethod : step === 'single' ? formTitle : t('addMultipleUsers')}
                        </h2>
                        {step === 'choose' && (
                            <p className="mt-0.5 text-body-sm text-text-secondary">{chooseSubtitle}</p>
                        )}
                    </div>

                    <button
                        type="button"
                        id="close-add-user-dialog-btn"
                        onClick={handleClose}
                        aria-label="Close dialog"
                        className="flex h-8 w-8 items-center justify-center rounded-control text-text-muted hover:bg-card hover:text-text-primary transition-colors"
                    >
                        <X size={18} strokeWidth={2} />
                    </button>
                </div>

                {/* Body */}
                <div className="px-6 py-5">
                    {step === 'choose' && (
                        <div className="grid grid-cols-2 gap-4">
                            {/* Single user card */}
                            <button
                                id="choose-single-user-btn"
                                type="button"
                                onClick={() => setStep('single')}
                                className={[
                                    'group flex flex-col items-center gap-4 rounded-card border border-border bg-card',
                                    'p-6 text-center transition-all duration-150',
                                    'hover:border-primary hover:shadow-md hover:-translate-y-0.5',
                                    'focus:outline-none focus:shadow-focus',
                                ].join(' ')}
                            >
                                <div className="flex h-14 w-14 items-center justify-center rounded-badge bg-primary-subtle text-primary group-hover:bg-primary group-hover:text-white transition-colors duration-150">
                                    <UserPlus size={24} strokeWidth={1.75} />
                                </div>
                                <div>
                                    <p className="text-h4 text-text-primary">{singleLabel}</p>
                                    <p className="mt-1 text-body-sm text-text-secondary">{singleDesc}</p>
                                </div>
                            </button>

                            {/* Bulk upload card */}
                            <button
                                id="choose-bulk-upload-btn"
                                type="button"
                                onClick={() => setStep('bulk')}
                                className={[
                                    'group flex flex-col items-center gap-4 rounded-card border border-border bg-card',
                                    'p-6 text-center transition-all duration-150',
                                    'hover:border-primary hover:shadow-md hover:-translate-y-0.5',
                                    'focus:outline-none focus:shadow-focus',
                                ].join(' ')}
                            >
                                <div className="flex h-14 w-14 items-center justify-center rounded-badge bg-primary-subtle text-primary group-hover:bg-primary group-hover:text-white transition-colors duration-150">
                                    <FileSpreadsheet size={24} strokeWidth={1.75} />
                                </div>
                                <div>
                                    <p className="text-h4 text-text-primary">{t('addMultipleUsers')}</p>
                                    <p className="mt-1 text-body-sm text-text-secondary">{t('addMultipleUsersDesc')}</p>
                                </div>
                            </button>
                        </div>
                    )}

                    {step === 'single' && (
                        <>
                            <button
                                type="button"
                                onClick={() => setStep('choose')}
                                className="mb-4 text-body-sm text-text-secondary hover:text-primary transition-colors"
                            >
                                ← {chooseMethod}
                            </button>
                            <SingleUserForm allowedRoles={allowedRoles} onSuccess={handleSuccess} />
                        </>
                    )}

                    {step === 'bulk' && (
                        <>
                            <button
                                type="button"
                                onClick={() => setStep('choose')}
                                className="mb-4 text-body-sm text-text-secondary hover:text-primary transition-colors"
                            >
                                ← {chooseMethod}
                            </button>
                            <BulkUserUploadPanel />
                        </>
                    )}
                </div>
            </div>
        </>
    );
}
