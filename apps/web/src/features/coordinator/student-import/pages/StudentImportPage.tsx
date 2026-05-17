import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Users, GraduationCap, Clock, ChevronLeft, ChevronRight } from 'lucide-react';

import {
    StudentImportHeader,
    ALL_ROLES,
    STUDENT_ONLY_ROLES,
} from '../components/StudentImportHeader';
import { AddUserDialog } from '../components/AddUserDialog';
import type { ViewerRole } from '../components/StudentImportHeader';
import type { UserManagementRole } from '../types/studentImport';
import { getUserList, getUserStats } from '../services/studentImportApi';
import { useAuth } from '../../../../features/auth/useAuth';
import {SelectField} from "../../../../components/SelectField.tsx";

interface StudentImportPageProps {
    viewerRole: ViewerRole;
}

interface StatCardProps {
    icon: React.ReactNode;
    label: string;
    value: string | number;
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

const ROLES: UserManagementRole[] = ['STUDENT', 'COORDINATOR', 'SUPERVISOR', 'TEACHING_ASSISTANT', 'ADMIN'];
const STATUSES = ['ACTIVE', 'PENDING', 'SUSPENDED'];
const PAGE_SIZE = 20;

export function StudentImportPage({ viewerRole }: StudentImportPageProps) {
    const { t } = useTranslation('studentImport');
    const { token } = useAuth();
    const queryClient = useQueryClient();

    const [isDialogOpen, setIsDialogOpen] = useState(false);
    const [search, setSearch] = useState('');
    const [roleFilter, setRoleFilter] = useState('');
    const [statusFilter, setStatusFilter] = useState('');
    const [page, setPage] = useState(0);

    const isAdmin = viewerRole === 'ADMIN';
    const allowedRoles: UserManagementRole[] = isAdmin ? ALL_ROLES : STUDENT_ONLY_ROLES;
    const visibleRoles = isAdmin ? ROLES : (['STUDENT'] as UserManagementRole[]);

    const { data: stats } = useQuery({
        queryKey: ['user-stats'],
        queryFn: () => getUserStats(token!),
        enabled: !!token,
    });

    const { data: userList, isLoading, isError } = useQuery({
        queryKey: ['user-list', page, search, roleFilter, statusFilter],
        queryFn: () =>
            getUserList(
                { page, size: PAGE_SIZE, search: search || undefined, role: roleFilter || undefined, status: statusFilter || undefined },
                token!
            ),
        enabled: !!token,
    });

    function handleDialogClose() {
        setIsDialogOpen(false);
    }

    function handleUserCreated() {
        setIsDialogOpen(false);
        queryClient.invalidateQueries({ queryKey: ['user-list'] });
        queryClient.invalidateQueries({ queryKey: ['user-stats'] });
    }

    function handleSearchChange(e: React.ChangeEvent<HTMLInputElement>) {
        setSearch(e.target.value);
        setPage(0);
    }

    function handleRoleChange(e: React.ChangeEvent<HTMLSelectElement>) {
        setRoleFilter(e.target.value);
        setPage(0);
    }

    function handleStatusChange(e: React.ChangeEvent<HTMLSelectElement>) {
        setStatusFilter(e.target.value);
        setPage(0);
    }

    const totalPages = userList?.totalPages ?? 0;
    const currentPage = userList?.page ?? 0;

    return (
        <div className="space-y-6">
            <StudentImportHeader
                viewerRole={viewerRole}
                onAddNewUser={() => setIsDialogOpen(true)}
            />

            {/* Stat cards */}
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
                <StatCard
                    icon={<Users size={22} strokeWidth={1.75} />}
                    label={t('totalUsers')}
                    value={stats?.totalUsers ?? '—'}
                    accent="default"
                />
                <StatCard
                    icon={<GraduationCap size={22} strokeWidth={1.75} />}
                    label={t('activeStudents')}
                    value={stats?.activeStudents ?? '—'}
                    accent="success"
                />
                <StatCard
                    icon={<Clock size={22} strokeWidth={1.75} />}
                    label={t('pendingSetup')}
                    value={stats?.pendingSetup ?? '—'}
                    accent="warning"
                />
            </div>

            {/* Filters */}
            <div className="flex flex-wrap gap-3">
                <input
                    type="text"
                    value={search}
                    onChange={handleSearchChange}
                    placeholder={t('filters.searchPlaceholder')}
                    className="flex-1 min-w-[200px] rounded-card border border-border bg-surface px-3 py-2 text-body text-text-primary placeholder:text-text-muted focus:outline-none focus:ring-2 focus:ring-primary"
                />
                <SelectField
                    value={roleFilter}
                    onChange={handleRoleChange}
                    className="rounded-card border border-border bg-surface px-3 py-2 text-body text-text-primary focus:outline-none focus:ring-2 focus:ring-primary"
                >
                    <option value="">{t('filters.allRoles')}</option>
                    {visibleRoles.map((r) => (
                        <option key={r} value={r}>
                            {t(`form.roles.${r}`)}
                        </option>
                    ))}
                </SelectField>
                <SelectField
                    value={statusFilter}
                    onChange={handleStatusChange}
                    className="rounded-card border border-border bg-surface px-3 py-2 text-body text-text-primary focus:outline-none focus:ring-2 focus:ring-primary"
                >
                    <option value="">{t('filters.allStatuses')}</option>
                    {STATUSES.map((s) => (
                        <option key={s} value={s}>
                            {t(`filters.status.${s}`)}
                        </option>
                    ))}
                </SelectField>
            </div>

            {/* User table */}
            <div className="bg-card rounded-card border border-border shadow-card overflow-hidden">
                {isLoading && (
                    <div className="px-6 py-10 text-center text-body text-text-muted">
                        {t('loadingUsers')}
                    </div>
                )}

                {isError && (
                    <div className="px-6 py-10 text-center text-body text-danger">
                        {t('errorLoadingUsers')}
                    </div>
                )}

                {!isLoading && !isError && userList?.content.length === 0 && (
                    <div className="flex flex-col items-center justify-center py-16 text-center">
                        <Users size={40} className="text-text-muted mb-4" strokeWidth={1.5} />
                        <p className="text-h4 text-text-primary">
                            {search || roleFilter || statusFilter
                                ? t('noResults')
                                : t('empty.title')}
                        </p>
                        {!search && !roleFilter && !statusFilter && (
                            <p className="mt-1 text-body-sm text-text-secondary">{t('empty.desc')}</p>
                        )}
                    </div>
                )}

                {!isLoading && !isError && userList && userList.content.length > 0 && (
                    <table className="w-full">
                        <thead className="bg-surface">
                            <tr>
                                <th className="px-4 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wide">
                                    {t('table.name')}
                                </th>
                                <th className="px-4 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wide">
                                    {t('table.email')}
                                </th>
                                <th className="px-4 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wide">
                                    {t('table.role')}
                                </th>
                                <th className="px-4 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wide">
                                    {t('table.status')}
                                </th>
                                {isAdmin && (
                                    <th className="px-4 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wide">
                                        {t('table.studentNumber')}
                                    </th>
                                )}
                                <th className="px-4 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wide">
                                    {t('table.department')}
                                </th>
                            </tr>
                        </thead>
                        <tbody className="divide-y divide-border">
                            {userList.content.map((user) => (
                                <tr key={user.id} className="hover:bg-card-hover transition-colors">
                                    <td className="px-4 py-3 text-body text-text-primary font-medium">
                                        {user.firstName} {user.lastName}
                                    </td>
                                    <td className="px-4 py-3 text-body text-text-secondary">
                                        {user.email}
                                    </td>
                                    <td className="px-4 py-3">
                                        <div className="flex flex-wrap gap-1">
                                            {user.roles.map((role) => (
                                                <span
                                                    key={role}
                                                    className="inline-flex items-center rounded-badge px-2.5 py-0.5 text-caption font-semibold bg-primary-subtle text-primary"
                                                >
                                                    {t(`form.roles.${role}`, { defaultValue: role })}
                                                </span>
                                            ))}
                                        </div>
                                    </td>
                                    <td className="px-4 py-3">
                                        <StatusBadge status={user.accountStatus} t={t} />
                                    </td>
                                    {isAdmin && (
                                        <td className="px-4 py-3 text-body text-text-secondary">
                                            {user.studentNumber ?? '—'}
                                        </td>
                                    )}
                                    <td className="px-4 py-3 text-body text-text-secondary">
                                        {user.department ?? '—'}
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                )}
            </div>

            {/* Pagination */}
            {!isLoading && !isError && userList && totalPages > 1 && (
                <div className="flex items-center justify-between">
                    <p className="text-body-sm text-text-muted">
                        {t('pagination.page')} {currentPage + 1} {t('pagination.of')} {totalPages}
                    </p>
                    <div className="flex gap-2">
                        <button
                            onClick={() => setPage((p) => Math.max(0, p - 1))}
                            disabled={currentPage === 0}
                            className="inline-flex items-center gap-1 rounded-card border border-border bg-card px-3 py-2 text-body-sm text-text-primary hover:bg-card-hover disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
                        >
                            <ChevronLeft size={16} />
                            {t('pagination.prev')}
                        </button>
                        <button
                            onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
                            disabled={currentPage >= totalPages - 1}
                            className="inline-flex items-center gap-1 rounded-card border border-border bg-card px-3 py-2 text-body-sm text-text-primary hover:bg-card-hover disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
                        >
                            {t('pagination.next')}
                            <ChevronRight size={16} />
                        </button>
                    </div>
                </div>
            )}

            {/* Dialog */}
            <AddUserDialog
                isOpen={isDialogOpen}
                onClose={handleDialogClose}
                allowedRoles={allowedRoles}
                isAdmin={isAdmin}
                onSuccess={handleUserCreated}
            />
        </div>
    );
}

function StatusBadge({ status, t }: { status: string; t: (key: string) => string }) {
    const styles: Record<string, string> = {
        ACTIVE: 'bg-success-subtle text-success',
        PENDING: 'bg-warning-subtle text-warning',
        SUSPENDED: 'bg-danger-subtle text-danger',
    };
    const cls = styles[status] ?? 'bg-surface text-text-muted';
    return (
        <span className={`inline-flex items-center rounded-badge px-2.5 py-0.5 text-caption font-semibold ${cls}`}>
            {t(`filters.status.${status}`)}
        </span>
    );
}
