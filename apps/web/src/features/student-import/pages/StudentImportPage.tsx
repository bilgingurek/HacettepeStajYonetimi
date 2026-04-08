import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Users, GraduationCap, Clock } from 'lucide-react';

import {
    StudentImportHeader,
    ALL_ROLES,
    STUDENT_ONLY_ROLES,
} from '../components/StudentImportHeader';
import { AddUserDialog } from '../components/AddUserDialog';
import type { ViewerRole } from '../components/StudentImportHeader';
import type { UserManagementRole } from '../types/studentImport';

interface StudentImportPageProps {
    viewerRole: ViewerRole;
}

interface StatCardProps {
    icon: React.ReactNode;
    label: string;
    value: string;
    accent?: 'default' | 'success' | 'warning';
}

function StatCard({ icon, label, value, accent = 'default' }: StatCardProps) {
    const accentColors: Record<string, string> = {
        default: 'bg-primary-subtle text-primary',
        success: 'bg-success-subtle text-success',
        warning: 'bg-warning-subtle text-warning',
    };

    return (
        <div className="flex items-center gap-4 rounded-card border border-border bg-card p-card-padding shadow-card">
            <div
                className={`flex h-12 w-12 shrink-0 items-center justify-center rounded-card ${accentColors[accent]}`}
            >
                {icon}
            </div>
            <div>
                <p className="text-caption text-text-muted uppercase tracking-wide">{label}</p>
                <p className="text-display text-text-primary leading-none mt-1">{value}</p>
            </div>
        </div>
    );
}

export function StudentImportPage({ viewerRole }: StudentImportPageProps) {
    const { t } = useTranslation('studentImport');
    const [isDialogOpen, setIsDialogOpen] = useState(false);

    const isAdmin = viewerRole === 'ADMIN';
    const allowedRoles: UserManagementRole[] = isAdmin ? ALL_ROLES : STUDENT_ONLY_ROLES;

    return (
        <div className="space-y-6">
            {/* Page header */}
            <StudentImportHeader
                viewerRole={viewerRole}
                onAddNewUser={() => setIsDialogOpen(true)}
            />

            {/* Stat cards */}
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
                <StatCard
                    icon={<Users size={22} strokeWidth={1.75} />}
                    label={t('totalUsers')}
                    value="—"
                    accent="default"
                />
                <StatCard
                    icon={<GraduationCap size={22} strokeWidth={1.75} />}
                    label={t('activeStudents')}
                    value="—"
                    accent="success"
                />
                <StatCard
                    icon={<Clock size={22} strokeWidth={1.75} />}
                    label={t('pendingSetup')}
                    value="—"
                    accent="warning"
                />
            </div>

            {/* Empty state */}
            <div className="flex flex-col items-center justify-center rounded-card border border-dashed border-border bg-card py-16 text-center">
                <Users size={40} className="text-text-muted mb-4" strokeWidth={1.5} />
                <p className="text-h4 text-text-primary">{t('empty.title')}</p>
                <p className="mt-1 text-body-sm text-text-secondary">{t('empty.desc')}</p>
            </div>

            {/* Dialog */}
            <AddUserDialog
                isOpen={isDialogOpen}
                onClose={() => setIsDialogOpen(false)}
                allowedRoles={allowedRoles}
                isAdmin={isAdmin}
            />
        </div>
    );
}
