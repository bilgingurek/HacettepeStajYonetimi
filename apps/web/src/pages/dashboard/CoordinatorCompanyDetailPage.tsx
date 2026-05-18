import { useState } from 'react';
import { useParams, useLocation, useNavigate } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import {
  Building2,
  ChevronDown,
  Globe,
  MapPin,
  AlertTriangle,
  Users,
  CheckCircle,
  Clock,
  Award,
  Pencil,
  Archive,
  MoreHorizontal,
  PauseCircle,
  Trash2,
} from 'lucide-react';
import { archiveCompany, changeCompanyStatus, deleteCompany, getAllCompanySectors, getCompany, getCompanyInternships, updateCompany } from '../../features/company/api';
import { CompanyFormModal } from '../../features/company/components/CompanyFormModal';
import { ConfirmModal } from '../../components/ConfirmModal';
import { Button } from '../../components/Button';
import { mergeDefaultCompanySectors } from '../../features/company/sectors';
import type { CompanyDTO } from '../../features/company/types';

type ModalState =
  | { type: 'edit'; company: CompanyDTO }
  | { type: 'archive'; company: CompanyDTO }
  | { type: 'delete'; company: CompanyDTO }
  | { type: 'status'; company: CompanyDTO }
  | null;

const STATUS_VARIANT: Record<string, string> = {
  APPROVED: 'bg-success-subtle text-success',
  COMPLETED: 'bg-info-subtle text-info',
  REJECTED: 'bg-danger-subtle text-danger',
  UNDER_REVIEW: 'bg-warning-subtle text-warning',
  REVISION_REQUIRED: 'bg-warning-subtle text-warning',
  RULE_CHECK_FAILED: 'bg-danger-subtle text-danger',
  SUBMITTED: 'bg-primary-subtle text-primary',
  DRAFT: 'bg-card text-text-muted',
  WAITING_COMPANY_CONFIRMATION: 'bg-warning-subtle text-warning',
  WAITING_DOCUMENTS: 'bg-warning-subtle text-warning',
  INVALIDATED: 'bg-danger-subtle text-danger',
};

const COMPANY_STATUS_BADGE: Record<string, string> = {
  APPROVED: 'bg-success-subtle text-success',
  PENDING_APPROVAL: 'bg-warning-subtle text-warning',
  DRAFT: 'bg-card text-text-muted border border-border',
  REJECTED: 'bg-danger-subtle text-danger',
  SUSPENDED: 'bg-warning-subtle text-warning',
  ARCHIVED: 'bg-card text-text-muted',
};

const NEXT_STATUSES: Record<string, string[]> = {
  DRAFT: ['PENDING_APPROVAL', 'APPROVED', 'REJECTED'],
  PENDING_APPROVAL: ['APPROVED', 'REJECTED'],
  APPROVED: ['SUSPENDED'],
  REJECTED: ['PENDING_APPROVAL', 'APPROVED'],
  SUSPENDED: ['APPROVED', 'ARCHIVED'],
  ARCHIVED: ['APPROVED'],
};

const internFilterControlClass = 'h-9 w-full rounded-control border border-border bg-card px-3 text-caption text-text-primary outline-none transition-colors focus:border-primary focus:ring-2 focus:ring-primary/15';
const internFilterSelectClass = `${internFilterControlClass} appearance-none cursor-pointer pr-8`;

function companyAbbr(name: string): string {
  const words = name.trim().split(/\s+/);
  return words.length >= 2 ? (words[0][0] + words[1][0]).toUpperCase() : name.slice(0, 2).toUpperCase();
}

function formatDate(d: string | null): string {
  if (!d) return '—';
  const [y, m, day] = d.split('-');
  return `${day}.${m}.${y}`;
}

function normalizeFilter(value: string): string {
  return value.trim().toLocaleLowerCase('tr-TR');
}

export function CoordinatorCompanyDetailPage() {
  const { id } = useParams<{ id: string }>();
  const location = useLocation();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const { t } = useTranslation('companies');
  const { t: tStats } = useTranslation('statistics');

  const companyId = Number(id);
  const isAdminDetail = location.pathname.startsWith('/admin/companies');
  const isManagedCompanyDetail = location.pathname.startsWith('/admin/companies') || location.pathname.startsWith('/coordinator/companies');
  const listPath = isAdminDetail ? '/admin/companies' : '/coordinator/companies';
  const [modal, setModal] = useState<ModalState>(null);
  const [formError, setFormError] = useState<string | null>(null);
  const [openActionMenu, setOpenActionMenu] = useState(false);
  const [pendingStatus, setPendingStatus] = useState<string>('');
  const [studentFilter, setStudentFilter] = useState('');
  const [numberFilter, setNumberFilter] = useState('');
  const [courseFilter, setCourseFilter] = useState('');
  const [internStatusFilter, setInternStatusFilter] = useState('');
  const [dateFilter, setDateFilter] = useState('');
  const [dayFilter, setDayFilter] = useState('');

  const {
    data: company,
    isLoading: companyLoading,
    isError: companyError,
  } = useQuery({
    queryKey: ['company', companyId],
    queryFn: () => getCompany(companyId),
    enabled: !!companyId,
  });

  const {
    data: internships,
    isLoading: internsLoading,
  } = useQuery({
    queryKey: ['company-internships', companyId],
    queryFn: () => getCompanyInternships(companyId),
    enabled: !!companyId,
  });

  const { data: sectors = [] } = useQuery({
    queryKey: ['company-sectors-all'],
    queryFn: getAllCompanySectors,
  });

  // Analytics derived from internship list
  const totalInterns = internships?.length ?? 0;
  const approvedCount = internships?.filter((i) => i.status === 'APPROVED').length ?? 0;
  const underReviewCount = internships?.filter((i) => i.status === 'UNDER_REVIEW').length ?? 0;
  const completedCount = internships?.filter((i) => i.status === 'COMPLETED').length ?? 0;
  const sectorNameByCode = new Map(mergeDefaultCompanySectors(sectors).map((sector) => [sector.code, sector.name]));
  const internshipRows = internships ?? [];
  const courseOptions = Array.from(
    new Set(internshipRows.map((internship) => internship.courseCode).filter((course): course is string => Boolean(course)))
  ).sort((a, b) => a.localeCompare(b, 'tr'));
  const statusOptions = Array.from(new Set(internshipRows.map((internship) => internship.status)))
    .sort((a, b) => tStats(`status.${a}`, { defaultValue: a }).localeCompare(tStats(`status.${b}`, { defaultValue: b }), 'tr'));
  const dayOptions = Array.from(
    new Set(internshipRows.map((internship) => internship.workingDays).filter((days): days is number => days !== null))
  ).sort((a, b) => a - b);
  const filteredInternships = internshipRows.filter((internship) => {
    const dateText = internship.startDate && internship.endDate
      ? `${formatDate(internship.startDate)} ${formatDate(internship.endDate)}`
      : t('detail.noDates');

    return (
      normalizeFilter(internship.studentName).includes(normalizeFilter(studentFilter)) &&
      normalizeFilter(internship.studentNumber).includes(normalizeFilter(numberFilter)) &&
      (courseFilter ? internship.courseCode === courseFilter : true) &&
      (internStatusFilter ? internship.status === internStatusFilter : true) &&
      normalizeFilter(dateText).includes(normalizeFilter(dateFilter)) &&
      (dayFilter ? String(internship.workingDays ?? '') === dayFilter : true)
    );
  });

  function sectorName(code: string) {
    return sectorNameByCode.get(code) ?? t(`sector.${code}`, { defaultValue: code });
  }

  function invalidateCompanyQueries(updatedCompanyId = companyId) {
    queryClient.invalidateQueries({ queryKey: ['company', updatedCompanyId] });
    queryClient.invalidateQueries({ queryKey: ['admin-companies'] });
    queryClient.invalidateQueries({ queryKey: ['coordinator-companies'] });
  }

  const updateMutation = useMutation({
    mutationFn: ({ id: targetId, data }: { id: number; data: Parameters<typeof updateCompany>[1] }) =>
      updateCompany(targetId, data),
    onSuccess: (updatedCompany) => {
      queryClient.setQueryData(['company', updatedCompany.id], updatedCompany);
      invalidateCompanyQueries(updatedCompany.id);
      setModal(null);
    },
    onError: (err: Error) => setFormError(err.message),
  });

  const statusMutation = useMutation({
    mutationFn: ({ id: targetId, status }: { id: number; status: string }) =>
      changeCompanyStatus(targetId, status),
    onSuccess: (updatedCompany) => {
      queryClient.setQueryData(['company', updatedCompany.id], updatedCompany);
      invalidateCompanyQueries(updatedCompany.id);
      setModal(null);
    },
  });

  const archiveMutation = useMutation({
    mutationFn: (targetId: number) => archiveCompany(targetId),
    onSuccess: (_data, targetId) => {
      queryClient.setQueryData<CompanyDTO | undefined>(['company', targetId], (current) =>
        current ? { ...current, status: 'ARCHIVED' } : current
      );
      invalidateCompanyQueries(targetId);
      setModal(null);
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (targetId: number) => deleteCompany(targetId),
    onSuccess: (_data, targetId) => {
      queryClient.removeQueries({ queryKey: ['company', targetId] });
      invalidateCompanyQueries(targetId);
      setModal(null);
      navigate(listPath);
    },
    onError: (err: Error) => setFormError(err.message),
  });

  function handleFormSubmit(values: { name: string; sector?: string; description?: string; website?: string; address?: string }) {
    setFormError(null);
    if (modal?.type === 'edit') {
      updateMutation.mutate({ id: modal.company.id, data: values });
    }
  }

  function deleteErrorText() {
    if (!formError) return null;
    return t(`form.errors.${formError}`, { defaultValue: t('admin.deleteFailed') });
  }

  if (companyLoading) {
    return (
      <div className="mx-auto max-w-5xl p-12 text-center">
        <p className="text-body-sm text-text-muted">{t('loading')}</p>
      </div>
    );
  }

  if (companyError || !company) {
    return (
      <div className="mx-auto max-w-5xl">
        <div className="rounded-card bg-danger-subtle border border-danger/20 p-6 flex items-start gap-3">
          <AlertTriangle size={18} className="shrink-0 text-danger mt-0.5" />
          <p className="text-body-sm text-text-primary">{t('error')}</p>
        </div>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-5xl space-y-6 pb-16" onClick={() => setOpenActionMenu(false)}>
      {/* Company header card */}
      <div className="rounded-card bg-card border border-border shadow-card p-6">
        <div className="flex items-start gap-5">
          {/* Avatar */}
          <div className="w-16 h-16 rounded-xl bg-primary-subtle text-primary text-xl font-bold flex items-center justify-center flex-shrink-0">
            {companyAbbr(company.name)}
          </div>

          {/* Info */}
          <div className="flex-1 min-w-0">
            <div className="flex items-start justify-between gap-4">
              <div className="min-w-0">
                <div className="flex items-center gap-3 flex-wrap">
                  <h1 className="text-h1 text-text-primary">{company.name}</h1>
                  {company.sector && (
                    <span className="text-caption px-2.5 py-0.5 rounded-full bg-primary-subtle text-primary font-semibold">
                      {sectorName(company.sector)}
                    </span>
                  )}
                  <span className={`text-caption px-2.5 py-0.5 rounded-full font-semibold ${COMPANY_STATUS_BADGE[company.status] ?? 'bg-card text-text-muted'}`}>
                    {t(`status.${company.status}`, { defaultValue: company.status })}
                  </span>
                </div>
              </div>

              {isManagedCompanyDetail && (
                <div className="flex shrink-0 items-center gap-1">
                  <Button
                    variant="secondary"
                    onClick={() => { setFormError(null); setModal({ type: 'edit', company }); }}
                    className="h-9 px-3"
                  >
                    <Pencil size={14} />
                    {t('admin.edit')}
                  </Button>

                  {((NEXT_STATUSES[company.status] ?? []).length > 0 || company.status !== 'ARCHIVED') && (
                    <div className="relative">
                      <button
                        type="button"
                        onClick={(e) => {
                          e.stopPropagation();
                          setOpenActionMenu((open) => !open);
                        }}
                        className="inline-flex h-9 w-9 items-center justify-center rounded-control border border-border bg-surface text-text-muted transition-colors hover:bg-card-hover hover:text-text-primary"
                        title={t('admin.moreActions')}
                      >
                        <MoreHorizontal size={16} />
                      </button>

                      {openActionMenu && (
                        <div
                          className="absolute right-0 top-full z-50 mt-1 w-48 rounded-card border border-border bg-surface py-1 shadow-xl"
                          onClick={(e) => e.stopPropagation()}
                        >
                          {(NEXT_STATUSES[company.status] ?? []).map((status) => (
                            <button
                              key={status}
                              type="button"
                              onClick={() => {
                                setPendingStatus(status);
                                setModal({ type: 'status', company });
                                setOpenActionMenu(false);
                              }}
                              className="flex w-full items-center gap-2 px-3 py-2 text-body-sm text-text-primary transition-colors hover:bg-card-hover"
                            >
                              {status === 'APPROVED' && <CheckCircle size={14} className="text-success" />}
                              {status === 'SUSPENDED' && <PauseCircle size={14} className="text-warning" />}
                              {status === 'REJECTED' && <AlertTriangle size={14} className="text-danger" />}
                              {!['APPROVED', 'SUSPENDED', 'REJECTED'].includes(status) && <Building2 size={14} className="text-text-muted" />}
                              {t(`status.${status}`, { defaultValue: status })}
                            </button>
                          ))}

                          {company.status !== 'ARCHIVED' && (
                            <div className="mt-1 border-t border-border pt-1">
                              <button
                                type="button"
                                onClick={() => {
                                  setModal({ type: 'archive', company });
                                  setOpenActionMenu(false);
                                }}
                                className="flex w-full items-center gap-2 px-3 py-2 text-body-sm text-danger transition-colors hover:bg-danger-subtle"
                              >
                                <Archive size={14} />
                                {t('admin.archive')}
                              </button>
                            </div>
                          )}

                          <div className="mt-1 border-t border-border pt-1">
                            <button
                              type="button"
                              onClick={() => {
                                setFormError(null);
                                setModal({ type: 'delete', company });
                                setOpenActionMenu(false);
                              }}
                              className="flex w-full items-center gap-2 px-3 py-2 text-body-sm text-danger transition-colors hover:bg-danger-subtle"
                            >
                              <Trash2 size={14} />
                              {t('admin.delete')}
                            </button>
                          </div>
                        </div>
                      )}
                    </div>
                  )}
                </div>
              )}
            </div>

            <p className="mt-2 text-body-sm text-text-secondary leading-relaxed">
              {company.description ?? t('detail.noDescription')}
            </p>

            <div className="mt-3 flex items-center gap-5 flex-wrap">
              {company.website && (
                <a
                  href={company.website}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="flex items-center gap-1.5 text-body-sm text-primary hover:underline"
                >
                  <Globe size={13} />
                  {t('detail.website')}
                </a>
              )}
              {company.address && (
                <span className="flex items-center gap-1.5 text-body-sm text-text-muted">
                  <MapPin size={13} />
                  {company.address}
                </span>
              )}
            </div>
          </div>
        </div>
      </div>

      {/* Analytics cards */}
      <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">
        <div className="rounded-card bg-card border border-border shadow-card p-5 flex items-center gap-4">
          <div className="w-10 h-10 rounded-lg bg-primary-subtle flex items-center justify-center flex-shrink-0">
            <Users size={18} className="text-primary" />
          </div>
          <div>
            <p className="text-caption text-text-muted uppercase tracking-wide">{t('detail.stats.totalInterns')}</p>
            <p className="text-2xl font-bold text-primary">{totalInterns}</p>
          </div>
        </div>

        <div className="rounded-card bg-card border border-border shadow-card p-5 flex items-center gap-4">
          <div className="w-10 h-10 rounded-lg bg-success-subtle flex items-center justify-center flex-shrink-0">
            <CheckCircle size={18} className="text-success" />
          </div>
          <div>
            <p className="text-caption text-text-muted uppercase tracking-wide">{t('detail.stats.approved')}</p>
            <p className="text-2xl font-bold text-success">{approvedCount}</p>
          </div>
        </div>

        <div className="rounded-card bg-card border border-border shadow-card p-5 flex items-center gap-4">
          <div className="w-10 h-10 rounded-lg bg-warning-subtle flex items-center justify-center flex-shrink-0">
            <Clock size={18} className="text-warning" />
          </div>
          <div>
            <p className="text-caption text-text-muted uppercase tracking-wide">{t('detail.stats.underReview')}</p>
            <p className="text-2xl font-bold text-warning">{underReviewCount}</p>
          </div>
        </div>

        <div className="rounded-card bg-card border border-border shadow-card p-5 flex items-center gap-4">
          <div className="w-10 h-10 rounded-lg bg-info-subtle flex items-center justify-center flex-shrink-0">
            <Award size={18} className="text-info" />
          </div>
          <div>
            <p className="text-caption text-text-muted uppercase tracking-wide">{t('detail.stats.completed')}</p>
            <p className="text-2xl font-bold text-info">{completedCount}</p>
          </div>
        </div>
      </div>

      {/* Internships table */}
      <div className="rounded-card bg-card border border-border shadow-card">
        <div className="px-6 py-4 border-b border-border">
          <h2 className="text-h3 text-text-primary flex items-center gap-2">
            <Building2 size={18} className="text-primary" />
            {t('detail.internshipsTitle')}
          </h2>
        </div>

        {internsLoading ? (
          <div className="p-10 text-center">
            <p className="text-body-sm text-text-muted">{t('detail.loadingInternships')}</p>
          </div>
        ) : internshipRows.length === 0 ? (
          <div className="p-10 text-center">
            <Building2 size={32} className="mx-auto text-text-muted mb-2" />
            <p className="text-body-sm text-text-muted">{t('detail.emptyInternships')}</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full min-w-[980px] table-fixed text-body-sm">
              <colgroup>
                <col className="w-[20%]" />
                <col className="w-[14%]" />
                <col className="w-[14%]" />
                <col className="w-[18%]" />
                <col className="w-[20%]" />
                <col className="w-[14%]" />
              </colgroup>
              <thead>
                <tr className="bg-primary-subtle">
                  <th className="px-5 pt-4 pb-2 text-left text-caption font-semibold text-text-muted">{t('detail.internTable.student')}</th>
                  <th className="px-5 pt-4 pb-2 text-left text-caption font-semibold text-text-muted">{t('detail.internTable.number')}</th>
                  <th className="px-5 pt-4 pb-2 text-left text-caption font-semibold text-text-muted">{t('detail.internTable.course')}</th>
                  <th className="px-5 pt-4 pb-2 text-left text-caption font-semibold text-text-muted">{t('detail.internTable.status')}</th>
                  <th className="px-5 pt-4 pb-2 text-left text-caption font-semibold text-text-muted">{t('detail.internTable.dates')}</th>
                  <th className="px-5 pt-4 pb-2 text-left text-caption font-semibold text-text-muted">{t('detail.internTable.days')}</th>
                </tr>
                <tr className="bg-primary-subtle border-b border-primary/20">
                  <th className="px-5 pb-3">
                    <input
                      value={studentFilter}
                      onChange={(e) => setStudentFilter(e.target.value)}
                      placeholder={t('detail.filters.student')}
                      className={internFilterControlClass}
                    />
                  </th>
                  <th className="px-5 pb-3">
                    <input
                      value={numberFilter}
                      onChange={(e) => setNumberFilter(e.target.value)}
                      placeholder={t('detail.filters.number')}
                      className={internFilterControlClass}
                    />
                  </th>
                  <th className="px-5 pb-3">
                    <div className="relative">
                      <select value={courseFilter} onChange={(e) => setCourseFilter(e.target.value)} className={internFilterSelectClass}>
                        <option value="">{t('detail.filters.allCourses')}</option>
                        {courseOptions.map((course) => (
                          <option key={course} value={course}>{course}</option>
                        ))}
                      </select>
                      <ChevronDown size={14} className="pointer-events-none absolute right-2.5 top-1/2 -translate-y-1/2 text-text-muted" />
                    </div>
                  </th>
                  <th className="px-5 pb-3">
                    <div className="relative">
                      <select value={internStatusFilter} onChange={(e) => setInternStatusFilter(e.target.value)} className={internFilterSelectClass}>
                        <option value="">{t('detail.filters.allStatuses')}</option>
                        {statusOptions.map((status) => (
                          <option key={status} value={status}>
                            {tStats(`status.${status}`, { defaultValue: status })}
                          </option>
                        ))}
                      </select>
                      <ChevronDown size={14} className="pointer-events-none absolute right-2.5 top-1/2 -translate-y-1/2 text-text-muted" />
                    </div>
                  </th>
                  <th className="px-5 pb-3">
                    <input
                      value={dateFilter}
                      onChange={(e) => setDateFilter(e.target.value)}
                      placeholder={t('detail.filters.dates')}
                      className={internFilterControlClass}
                    />
                  </th>
                  <th className="px-5 pb-3">
                    <div className="relative">
                      <select value={dayFilter} onChange={(e) => setDayFilter(e.target.value)} className={internFilterSelectClass}>
                        <option value="">{t('detail.filters.allDays')}</option>
                        {dayOptions.map((days) => (
                          <option key={days} value={days}>{days}</option>
                        ))}
                      </select>
                      <ChevronDown size={14} className="pointer-events-none absolute right-2.5 top-1/2 -translate-y-1/2 text-text-muted" />
                    </div>
                  </th>
                </tr>
              </thead>
              <tbody>
                {filteredInternships.length === 0 ? (
                  <tr>
                    <td colSpan={6} className="px-6 py-10 text-center text-body-sm text-text-muted">
                      {t('detail.emptyFilteredInternships')}
                    </td>
                  </tr>
                ) : filteredInternships.map((intern) => (
                  <tr
                    key={intern.id}
                    className="border-b border-border/50 hover:bg-card-hover transition-colors"
                  >
                    <td className="px-6 py-4 font-medium text-text-primary">{intern.studentName}</td>
                    <td className="px-6 py-4 text-text-secondary font-mono text-caption">{intern.studentNumber}</td>
                    <td className="px-6 py-4">
                      {intern.courseCode ? (
                        <span className="text-caption px-2 py-0.5 rounded bg-primary-subtle text-primary font-semibold">
                          {intern.courseCode}
                        </span>
                      ) : (
                        <span className="text-text-muted">—</span>
                      )}
                    </td>
                    <td className="px-6 py-4">
                      <span
                        className={`text-caption px-2.5 py-0.5 rounded-full font-semibold ${
                          STATUS_VARIANT[intern.status] ?? 'bg-card text-text-muted'
                        }`}
                      >
                        {tStats(`status.${intern.status}`, { defaultValue: intern.status })}
                      </span>
                    </td>
                    <td className="px-6 py-4 text-text-secondary whitespace-nowrap">
                      {intern.startDate && intern.endDate
                        ? `${formatDate(intern.startDate)} – ${formatDate(intern.endDate)}`
                        : t('detail.noDates')}
                    </td>
                    <td className="px-6 py-4 text-text-secondary">
                      {intern.workingDays ?? '—'}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <CompanyFormModal
        isOpen={modal?.type === 'edit'}
        onClose={() => setModal(null)}
        onSubmit={handleFormSubmit}
        isLoading={updateMutation.isPending}
        serverError={formError}
        initial={modal?.type === 'edit' ? modal.company : null}
      />

      <ConfirmModal
        isOpen={modal?.type === 'status'}
        onClose={() => setModal(null)}
        onConfirm={() => {
          if (modal?.type === 'status') {
            statusMutation.mutate({ id: modal.company.id, status: pendingStatus });
          }
        }}
        title={t('admin.statusConfirmTitle')}
        description={t('admin.statusConfirmDesc', { status: t(`status.${pendingStatus}`, { defaultValue: pendingStatus }) })}
        confirmText={t('admin.confirmYes')}
        cancelText={t('form.cancel')}
        isLoading={statusMutation.isPending}
      />

      <ConfirmModal
        isOpen={modal?.type === 'archive'}
        onClose={() => setModal(null)}
        onConfirm={() => {
          if (modal?.type === 'archive') archiveMutation.mutate(modal.company.id);
        }}
        title={t('admin.archiveConfirmTitle')}
        description={t('admin.archiveConfirmDesc', { name: modal?.type === 'archive' ? modal.company.name : '' })}
        confirmText={t('admin.archive')}
        cancelText={t('form.cancel')}
        variant="danger"
        isLoading={archiveMutation.isPending}
      />

      <ConfirmModal
        isOpen={modal?.type === 'delete'}
        onClose={() => { setModal(null); setFormError(null); }}
        onConfirm={() => {
          if (modal?.type === 'delete') deleteMutation.mutate(modal.company.id);
        }}
        title={t('admin.deleteConfirmTitle')}
        description={t('admin.deleteConfirmDesc', { name: modal?.type === 'delete' ? modal.company.name : '' })}
        confirmText={t('admin.delete')}
        cancelText={t('form.cancel')}
        variant="danger"
        isLoading={deleteMutation.isPending}
        errorText={deleteErrorText()}
      />
    </div>
  );
}
