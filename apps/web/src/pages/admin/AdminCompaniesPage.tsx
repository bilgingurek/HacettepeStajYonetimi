import { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Building2, Plus, Search, AlertTriangle, Pencil, Archive, MoreHorizontal, CheckCircle, PauseCircle, ChevronDown, Trash2 } from 'lucide-react';
import { getAllCompanies, createCompany, updateCompany, changeCompanyStatus, archiveCompany, deleteCompany, getAllCompanySectors } from '../../features/company/api';
import { CompanyFormModal } from '../../features/company/components/CompanyFormModal';
import { ConfirmModal } from '../../components/ConfirmModal';
import { Button } from '../../components/Button';
import { mergeDefaultCompanySectors } from '../../features/company/sectors';
import type { CompanyDTO } from '../../features/company/types';

type ModalState =
  | { type: 'create' }
  | { type: 'edit'; company: CompanyDTO }
  | { type: 'archive'; company: CompanyDTO }
  | { type: 'delete'; company: CompanyDTO }
  | { type: 'status'; company: CompanyDTO }
  | null;

type ActionMenuState = {
  company: CompanyDTO;
  left: number;
  top: number;
} | null;

const STATUS_BADGE: Record<string, string> = {
  APPROVED: 'bg-success-subtle text-success',
  PENDING_APPROVAL: 'bg-warning-subtle text-warning',
  DRAFT: 'bg-card text-text-muted border border-border',
  REJECTED: 'bg-danger-subtle text-danger',
  SUSPENDED: 'bg-warning-subtle text-warning',
  ARCHIVED: 'bg-card text-text-muted',
};

function companyAbbr(name: string): string {
  const words = name.trim().split(/\s+/);
  return words.length >= 2 ? (words[0][0] + words[1][0]).toUpperCase() : name.slice(0, 2).toUpperCase();
}

const NEXT_STATUSES: Record<string, string[]> = {
  DRAFT: ['PENDING_APPROVAL', 'APPROVED', 'REJECTED'],
  PENDING_APPROVAL: ['APPROVED', 'REJECTED'],
  APPROVED: ['SUSPENDED'],
  REJECTED: ['PENDING_APPROVAL', 'APPROVED'],
  SUSPENDED: ['APPROVED', 'ARCHIVED'],
  ARCHIVED: ['APPROVED'],
};

const filterControlClass = 'h-10 w-full rounded-control border border-border bg-surface text-body-sm text-text-primary outline-none transition-colors focus:border-primary focus:ring-2 focus:ring-primary/15';
const selectControlClass = `${filterControlClass} cursor-pointer appearance-none px-3 pr-9`;

export function AdminCompaniesPage() {
  const { t } = useTranslation('companies');
  const navigate = useNavigate();
  const location = useLocation();
  const queryClient = useQueryClient();
  const listPath = location.pathname.startsWith('/coordinator/companies') ? '/coordinator/companies' : '/admin/companies';

  const [modal, setModal] = useState<ModalState>(null);
  const [search, setSearch] = useState('');
  const [sectorFilter, setSectorFilter] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [internFilter, setInternFilter] = useState('');
  const [formError, setFormError] = useState<string | null>(null);
  const [openActionMenu, setOpenActionMenu] = useState<ActionMenuState>(null);
  const [pendingStatus, setPendingStatus] = useState<string>('');

  const { data, isLoading, isError } = useQuery({
    queryKey: ['admin-companies'],
    queryFn: getAllCompanies,
  });

  const { data: sectors = [] } = useQuery({
    queryKey: ['company-sectors-all'],
    queryFn: getAllCompanySectors,
  });

  function invalidateCompanyQueries(companyId?: number) {
    queryClient.invalidateQueries({ queryKey: ['admin-companies'] });
    queryClient.invalidateQueries({ queryKey: ['coordinator-companies'] });
    if (companyId) {
      queryClient.invalidateQueries({ queryKey: ['company', companyId] });
    }
  }

  const createMutation = useMutation({
    mutationFn: createCompany,
    onSuccess: (company) => {
      invalidateCompanyQueries(company.id);
      setModal(null);
    },
    onError: (err: Error) => setFormError(err.message),
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: Parameters<typeof updateCompany>[1] }) =>
      updateCompany(id, data),
    onSuccess: (company) => {
      invalidateCompanyQueries(company.id);
      setModal(null);
    },
    onError: (err: Error) => setFormError(err.message),
  });

  const statusMutation = useMutation({
    mutationFn: ({ id, status }: { id: number; status: string }) =>
      changeCompanyStatus(id, status),
    onSuccess: (company) => {
      invalidateCompanyQueries(company.id);
      setModal(null);
    },
  });

  const archiveMutation = useMutation({
    mutationFn: (id: number) => archiveCompany(id),
    onSuccess: (_data, id) => {
      invalidateCompanyQueries(id);
      setModal(null);
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => deleteCompany(id),
    onSuccess: (_data, id) => {
      invalidateCompanyQueries(id);
      setModal(null);
    },
    onError: (err: Error) => setFormError(err.message),
  });

  const companies = data ?? [];
  const mergedSectors = mergeDefaultCompanySectors(sectors);
  const sectorNameByCode = new Map(mergedSectors.map((sector) => [sector.code, sector.name]));
  const sectorOptions = Array.from(
    new Set([
      ...mergedSectors.map((sector) => sector.code),
      ...companies.map((company) => company.sector).filter((sector): sector is string => Boolean(sector)),
    ])
  ).sort((a, b) => sectorName(a).localeCompare(sectorName(b), 'tr'));

  function sectorName(code: string) {
    return sectorNameByCode.get(code) ?? t(`sector.${code}`, { defaultValue: code });
  }

  const filtered = companies.filter((c) => {
    const matchName = c.name.toLowerCase().includes(search.toLowerCase());
    const matchSector = sectorFilter ? c.sector === sectorFilter : true;
    const matchStatus = statusFilter ? c.status === statusFilter : true;
    const matchInterns = internFilter === 'WITH_INTERNS'
      ? c.internshipCount > 0
      : internFilter === 'WITHOUT_INTERNS'
        ? c.internshipCount === 0
        : true;
    return matchName && matchSector && matchStatus && matchInterns;
  });

  function navigateToCompany(company: CompanyDTO) {
    navigate(`${listPath}/${company.id}`, { state: { companyName: company.name } });
  }

  function openMenuForCompany(company: CompanyDTO, button: HTMLButtonElement) {
    const menuWidth = 208;
    const menuHeight = 260;
    const rect = button.getBoundingClientRect();
    const left = Math.max(8, Math.min(rect.right - menuWidth, window.innerWidth - menuWidth - 8));
    const shouldOpenUp = rect.bottom + menuHeight > window.innerHeight;
    const top = shouldOpenUp
      ? Math.max(8, rect.top - menuHeight - 8)
      : Math.min(rect.bottom + 8, window.innerHeight - menuHeight - 8);
    setOpenActionMenu({ company, left, top });
  }

  function handleFormSubmit(values: { name: string; sector?: string; description?: string; website?: string; address?: string }) {
    setFormError(null);
    if (modal?.type === 'create') {
      createMutation.mutate({ name: values.name, sector: values.sector, description: values.description, website: values.website, address: values.address });
    } else if (modal?.type === 'edit') {
      updateMutation.mutate({ id: modal.company.id, data: values });
    }
  }

  function deleteErrorText() {
    if (!formError) return null;
    return t(`form.errors.${formError}`, { defaultValue: t('admin.deleteFailed') });
  }

  const isFormLoading = createMutation.isPending || updateMutation.isPending;

  return (
    <div className="space-y-4 pb-16" onClick={() => setOpenActionMenu(null)}>

      {/* Loading */}
      {isLoading && (
        <div className="rounded-card bg-card border border-border shadow-card p-12 text-center">
          <p className="text-body-sm text-text-muted">{t('loading')}</p>
        </div>
      )}

      {/* Error */}
      {isError && (
        <div className="rounded-card bg-danger-subtle border border-danger/20 p-6 flex items-start gap-3">
          <AlertTriangle size={18} className="shrink-0 text-danger mt-0.5" />
          <p className="text-body-sm text-text-primary">{t('error')}</p>
        </div>
      )}

      {/* Table */}
      {!isLoading && !isError && (
        <div
          className="rounded-card border border-border bg-card shadow-card"
          onClick={() => setOpenActionMenu(null)}
        >
          <div className="overflow-x-auto">
            <table className="w-full min-w-[960px] text-body-sm">
              <thead>
                <tr className="border-b border-primary/20 bg-primary-subtle">
                  <th className="px-5 py-4 text-left align-bottom">
                    <label className="flex flex-col gap-2">
                      <span className="text-caption font-semibold uppercase tracking-wide text-text-muted">
                        {t('table.company')}
                      </span>
                      <div className="relative">
                        <Search size={15} className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-text-muted" />
                        <input
                          type="text"
                          value={search}
                          onChange={(e) => setSearch(e.target.value)}
                          placeholder={t('search')}
                          className={`${filterControlClass} pl-9 pr-3`}
                        />
                      </div>
                    </label>
                  </th>
                  <th className="w-52 px-5 py-4 text-left align-bottom">
                    <label className="flex flex-col gap-2">
                      <span className="text-caption font-semibold uppercase tracking-wide text-text-muted">
                        {t('table.sector')}
                      </span>
                      <div className="relative">
                        <select
                          value={sectorFilter}
                          onChange={(e) => setSectorFilter(e.target.value)}
                          className={selectControlClass}
                        >
                          <option value="">{t('admin.allSectors')}</option>
                          {sectorOptions.map((sector) => (
                            <option key={sector} value={sector}>
                              {sectorName(sector)}
                            </option>
                          ))}
                        </select>
                        <ChevronDown size={16} className="pointer-events-none absolute right-3 top-1/2 -translate-y-1/2 text-text-muted" />
                      </div>
                    </label>
                  </th>
                  <th className="w-48 px-5 py-4 text-left align-bottom">
                    <label className="flex flex-col gap-2">
                      <span className="text-caption font-semibold uppercase tracking-wide text-text-muted">
                        {t('table.status')}
                      </span>
                      <div className="relative">
                        <select
                          value={statusFilter}
                          onChange={(e) => setStatusFilter(e.target.value)}
                          className={selectControlClass}
                        >
                          <option value="">{t('admin.allStatuses')}</option>
                          {['APPROVED', 'PENDING_APPROVAL', 'DRAFT', 'REJECTED', 'SUSPENDED', 'ARCHIVED'].map((s) => (
                            <option key={s} value={s}>{t(`status.${s}`)}</option>
                          ))}
                        </select>
                        <ChevronDown size={16} className="pointer-events-none absolute right-3 top-1/2 -translate-y-1/2 text-text-muted" />
                      </div>
                    </label>
                  </th>
                  <th className="w-48 px-5 py-4 text-left align-bottom">
                    <label className="flex flex-col gap-2">
                      <span className="text-caption font-semibold uppercase tracking-wide text-text-muted">
                        {t('table.activeInterns')}
                      </span>
                      <div className="relative">
                        <select
                          value={internFilter}
                          onChange={(e) => setInternFilter(e.target.value)}
                          className={selectControlClass}
                        >
                          <option value="">{t('admin.allInternCounts')}</option>
                          <option value="WITH_INTERNS">{t('admin.withInterns')}</option>
                          <option value="WITHOUT_INTERNS">{t('admin.withoutInterns')}</option>
                        </select>
                        <ChevronDown size={16} className="pointer-events-none absolute right-3 top-1/2 -translate-y-1/2 text-text-muted" />
                      </div>
                    </label>
                  </th>
                  <th className="w-40 px-5 py-4 text-right align-bottom">
                    <div className="flex flex-col items-end gap-2">
                      <span className="text-caption font-semibold uppercase tracking-wide text-text-muted">
                        {t('table.action')}
                      </span>
                      <Button
                        onClick={() => { setFormError(null); setModal({ type: 'create' }); }}
                        className="h-10 min-w-[136px] whitespace-nowrap px-4"
                      >
                        <Plus size={16} />
                        {t('admin.newButton')}
                      </Button>
                    </div>
                  </th>
                </tr>
              </thead>
              <tbody className="divide-y divide-border">
                {filtered.length === 0 ? (
                  <tr>
                    <td colSpan={5} className="px-6 py-12 text-center">
                      <Building2 size={36} className="mx-auto mb-3 text-text-muted" />
                      <p className="text-body-sm text-text-muted">{t('empty')}</p>
                    </td>
                  </tr>
                ) : (
                  <>
                    {filtered.map((co) => (
                      <tr key={co.id} className="transition-colors hover:bg-card-hover">
                        {/* Company name + avatar */}
                        <td className="px-6 py-4">
                          <button
                            type="button"
                            onClick={() => navigateToCompany(co)}
                            className="group flex w-full items-center gap-3 rounded-control text-left transition-colors focus:outline-none focus:shadow-focus"
                          >
                            <span className="flex h-9 w-9 flex-shrink-0 items-center justify-center rounded-md bg-primary-subtle text-caption font-bold text-primary">
                              {companyAbbr(co.name)}
                            </span>
                            <div className="min-w-0">
                              <p className="font-semibold text-text-primary group-hover:text-primary">{co.name}</p>
                              {co.website && (
                                <span className="block text-caption text-text-muted">
                                  {co.website.replace(/^https?:\/\//, '')}
                                </span>
                              )}
                            </div>
                          </button>
                        </td>

                        {/* Sector */}
                        <td className="px-6 py-4">
                          {co.sector ? (
                            <span className="rounded-badge bg-primary-subtle px-2.5 py-1 text-caption font-semibold text-primary">
                              {sectorName(co.sector)}
                            </span>
                          ) : (
                            <span className="text-text-muted">{t('notAvailable')}</span>
                          )}
                        </td>

                        {/* Status */}
                        <td className="px-6 py-4">
                          <span className={`rounded-badge px-2.5 py-1 text-caption font-semibold ${STATUS_BADGE[co.status] ?? 'bg-card text-text-muted'}`}>
                            {t(`status.${co.status}`, { defaultValue: co.status })}
                          </span>
                        </td>

                        {/* Intern count */}
                        <td className="px-6 py-4">
                          {co.internshipCount > 0 ? (
                            <span className="font-semibold text-text-primary">{co.internshipCount}</span>
                          ) : (
                            <span className="text-caption text-text-muted">{t('noInterns')}</span>
                          )}
                        </td>

                        {/* Actions */}
                        <td className="px-6 py-4">
                          <div className="flex items-center justify-end gap-1">
                            <button
                              type="button"
                              onClick={() => { setFormError(null); setModal({ type: 'edit', company: co }); }}
                              className="inline-flex h-8 w-8 items-center justify-center rounded-control border border-transparent text-text-muted transition-colors hover:border-border hover:bg-bg-subtle hover:text-primary"
                              title={t('admin.edit')}
                            >
                              <Pencil size={14} />
                            </button>

                            {((NEXT_STATUSES[co.status] ?? []).length > 0 || co.status !== 'ARCHIVED') && (
                              <div>
                                <button
                                  type="button"
                                  onClick={(e) => {
                                    e.stopPropagation();
                                    if (openActionMenu?.company.id === co.id) {
                                      setOpenActionMenu(null);
                                    } else {
                                      openMenuForCompany(co, e.currentTarget);
                                    }
                                  }}
                                  className="inline-flex h-8 w-8 items-center justify-center rounded-control border border-transparent text-text-muted transition-colors hover:border-border hover:bg-bg-subtle hover:text-text-primary"
                                  title={t('admin.moreActions')}
                                >
                                  <MoreHorizontal size={15} />
                                </button>
                              </div>
                            )}
                          </div>
                        </td>
                      </tr>
                    ))}
                  </>
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {openActionMenu && (
        <div
          className="fixed z-[90] w-52 rounded-card border border-border bg-surface py-1 shadow-xl"
          style={{ left: openActionMenu.left, top: openActionMenu.top }}
          onClick={(e) => e.stopPropagation()}
        >
          {(NEXT_STATUSES[openActionMenu.company.status] ?? []).map((status) => (
            <button
              key={status}
              type="button"
              onClick={() => {
                setPendingStatus(status);
                setModal({ type: 'status', company: openActionMenu.company });
                setOpenActionMenu(null);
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

          {openActionMenu.company.status !== 'ARCHIVED' && (
            <div className="mt-1 border-t border-border pt-1">
              <button
                type="button"
                onClick={() => {
                  setModal({ type: 'archive', company: openActionMenu.company });
                  setOpenActionMenu(null);
                }}
                className="flex w-full items-center gap-2 px-3 py-2 text-body-sm text-text-primary transition-colors hover:bg-card-hover"
              >
                <Archive size={14} className="text-warning" />
                {t('admin.archive')}
              </button>
            </div>
          )}

          <div className="mt-1 border-t border-border pt-1">
            <button
              type="button"
              onClick={() => {
                setModal({ type: 'delete', company: openActionMenu.company });
                setFormError(null);
                setOpenActionMenu(null);
              }}
              className="flex w-full items-center gap-2 px-3 py-2 text-body-sm text-danger transition-colors hover:bg-danger-subtle"
            >
              <Trash2 size={14} />
              {t('admin.delete')}
            </button>
          </div>
        </div>
      )}

      {/* Create / Edit modal */}
      <CompanyFormModal
        isOpen={modal?.type === 'create' || modal?.type === 'edit'}
        onClose={() => setModal(null)}
        onSubmit={handleFormSubmit}
        isLoading={isFormLoading}
        serverError={formError}
        initial={modal?.type === 'edit' ? modal.company : null}
      />

      {/* Status change confirm */}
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

      {/* Archive confirm */}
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
