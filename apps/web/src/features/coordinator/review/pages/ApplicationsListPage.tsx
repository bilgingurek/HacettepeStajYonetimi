import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useQuery, keepPreviousData } from '@tanstack/react-query';
import { ChevronLeft, ChevronRight, ClipboardList, Search, X } from 'lucide-react';
import {
  listApplications,
  type ApplicationSummary,
  type InternshipStatus,
} from '../../../../services/coordinatorReview';
import {SelectField} from "../../../../components/SelectField.tsx";

const STATUS_STYLES: Record<InternshipStatus, string> = {
  UNDER_REVIEW: 'bg-primary-subtle text-primary',
  APPROVED: 'bg-success-subtle text-success-fg',
  REJECTED: 'bg-danger-subtle text-danger',
  REVISION_REQUIRED: 'bg-warning-subtle text-warning-fg',
  DRAFT: 'bg-surface text-text-muted',
  SUBMITTED: 'bg-info-subtle text-primary',
  RULE_CHECK_FAILED: 'bg-danger-subtle text-danger',
  WAITING_COMPANY_CONFIRMATION: 'bg-warning-subtle text-warning-fg',
  WAITING_DOCUMENTS: 'bg-warning-subtle text-warning-fg',
  INVALIDATED: 'bg-surface text-text-muted',
  COMPLETED: 'bg-success-subtle text-success-fg',
};

const FILTERABLE_STATUSES: InternshipStatus[] = [
  'SUBMITTED',
  'UNDER_REVIEW',
  'REVISION_REQUIRED',
  'APPROVED',
  'REJECTED',
  'WAITING_COMPANY_CONFIRMATION',
  'WAITING_DOCUMENTS',
  'RULE_CHECK_FAILED',
  'INVALIDATED',
  'COMPLETED',
];

const PAGE_SIZE = 20;

function formatDate(iso: string) {
  return new Date(iso).toLocaleDateString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  });
}

export function ApplicationsListPage() {
  const { t } = useTranslation('dashboard');
  const navigate = useNavigate();

  const [searchInput, setSearchInput] = useState('');
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState<InternshipStatus | ''>('');
  const [page, setPage] = useState(0);

  // Debounce the search input by 300ms so each keystroke doesn't hit the API.
  useEffect(() => {
    const handle = setTimeout(() => {
      setSearch(searchInput);
      setPage(0);
    }, 300);
    return () => clearTimeout(handle);
  }, [searchInput]);

  // Status filter changes reset page immediately (no debounce).
  useEffect(() => {
    setPage(0);
  }, [statusFilter]);

  const queryStatuses = useMemo<InternshipStatus[] | undefined>(
    () => (statusFilter ? [statusFilter] : undefined),
    [statusFilter],
  );

  const { data, isLoading, isError } = useQuery({
    queryKey: ['review-applications', page, search, statusFilter],
    queryFn: () =>
      listApplications({
        page,
        size: PAGE_SIZE,
        search: search || undefined,
        status: queryStatuses,
      }),
    placeholderData: keepPreviousData,
  });

  const applications: ApplicationSummary[] = data?.content ?? [];
  const totalPages = data?.totalPages ?? 0;
  const totalElements = data?.totalElements ?? 0;
  const currentPage = data?.number ?? page;
  const hasFilters = search.length > 0 || statusFilter !== '';

  const showingFrom = totalElements === 0 ? 0 : currentPage * PAGE_SIZE + 1;
  const showingTo = Math.min(totalElements, (currentPage + 1) * PAGE_SIZE);

  function clearFilters() {
    setSearchInput('');
    setSearch('');
    setStatusFilter('');
    setPage(0);
  }

  return (
    <div className="flex flex-col gap-section-gap">

      <div className="rounded-card border border-border bg-card shadow-card overflow-hidden">
        <div className="border-b border-primary/20 bg-primary-subtle p-4">
          <div className="grid gap-4 lg:grid-cols-[minmax(0,1fr)_260px_auto] lg:items-end">
            <label className="flex flex-col gap-2">
        <span className="text-caption font-semibold uppercase tracking-wide text-text-muted">
          {t('review.searchLabel', {defaultValue: 'Arama'})}
        </span>

              <div className="relative">
                <Search
                    size={16}
                    className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-text-muted"
                />

                <input
                    type="text"
                    value={searchInput}
                    onChange={(e) => setSearchInput(e.target.value)}
                    placeholder={t('review.searchPlaceholder')}
                    className="h-10 w-full rounded-control border border-border bg-surface pl-9 pr-3 text-body-sm text-text-primary placeholder:text-text-muted outline-none transition-colors focus:border-primary focus:ring-2 focus:ring-primary/15"
                />
              </div>
            </label>

            <label className="flex flex-col gap-2">
        <span className="text-caption font-semibold uppercase tracking-wide text-text-muted">
          {t('review.tableStatus')}
        </span>

              <SelectField
                  value={statusFilter}
                  onChange={(e) => setStatusFilter(e.target.value as InternshipStatus | '')}
                  className="h-10 w-full rounded-control border border-border bg-surface px-3 text-body-sm text-text-primary outline-none transition-colors focus:border-primary focus:ring-2 focus:ring-primary/15"
              >
                <option value="">{t('review.filterAllStatuses')}</option>
                {FILTERABLE_STATUSES.map((s) => (
                    <option key={s} value={s}>
                      {t(`review.status.${s}`, s)}
                    </option>
                ))}
              </SelectField>
            </label>

            <div className="flex lg:justify-end">
              {hasFilters && (
                  <button
                      type="button"
                      onClick={clearFilters}
                      className="inline-flex h-10 items-center gap-1 rounded-control border border-border bg-surface px-3 text-body-sm text-text-muted transition-colors hover:bg-card-hover"
                  >
                    <X size={14}/>
                    {t('review.clearFilters')}
                  </button>
              )}
            </div>
          </div>
        </div>

        {isLoading && (
            <div className="px-6 py-12 text-center text-body text-text-muted">
              {t('review.loading')}
            </div>
        )}

        {!isLoading && isError && (
            <div className="px-6 py-12 text-center text-body text-danger">
              {t('review.serverError')}
            </div>
        )}

        {!isLoading && !isError && applications.length === 0 && (
            <div className="px-6 py-12 text-center">
              <ClipboardList size={32} className="mx-auto mb-3 text-text-muted"/>
              <p className="text-body text-text-muted">
                {hasFilters ? t('review.emptyFiltered') : t('review.empty')}
              </p>
            </div>
        )}

        {!isLoading && !isError && applications.length > 0 && (
            <table className="w-full">
              <thead>
              <tr className="border-b border-border bg-surface">
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider">
                  {t('review.tableStudentName')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-32">
                  {t('review.tableStudentNumber')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-28">
                  {t('review.tableCourse')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-36">
                  {t('review.tableSubmitted')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-36">
                  {t('review.tableStatus')}
                </th>
                <th className="px-6 py-3 text-right text-caption text-text-muted font-semibold uppercase tracking-wider w-28">
                  {t('review.tableActions')}
                </th>
              </tr>
              </thead>

              <tbody className="divide-y divide-border">
              {applications.map((app) => (
                  <tr
                      key={app.internshipId}
                      className="hover:bg-card-hover transition-colors duration-150"
                  >
                    <td className="px-6 py-4">
                      <p className="text-body-sm font-semibold text-text-primary">
                        {app.studentName}
                      </p>
                      <p className="mt-0.5 text-caption text-text-muted">
                        {app.studentEmail}
                      </p>
                    </td>

                    <td className="px-6 py-4 text-body-sm text-text-secondary">
                      {app.studentNumber ?? '—'}
                    </td>

                    <td className="px-6 py-4">
              <span className="rounded-badge bg-primary-subtle px-2.5 py-1 text-micro font-semibold text-primary">
                {app.courseCode ?? '—'}
              </span>
                    </td>

                    <td className="px-6 py-4 text-body-sm text-text-muted">
                      {formatDate(app.submittedAt)}
                    </td>

                    <td className="px-6 py-4">
              <span
                  className={[
                    'inline-flex items-center rounded-badge px-2.5 py-0.5 text-caption font-semibold',
                    STATUS_STYLES[app.status] ?? 'bg-surface text-text-muted',
                  ].join(' ')}
              >
                {t(`review.status.${app.status}`, app.status)}
              </span>
                    </td>

                    <td className="px-6 py-4 text-right">
                      <button
                          type="button"
                          onClick={() => navigate(`/coordinator/applications/${app.internshipId}`)}
                          className="text-body-sm font-semibold text-primary hover:underline"
                      >
                        {t('review.actionReview')}
                      </button>
                    </td>
                  </tr>
              ))}
              </tbody>
            </table>
        )}
      </div>

      {!isLoading && !isError && totalElements > 0 && (
          <div className="flex items-center justify-between">
            <p className="text-body-sm text-text-muted">
              {t('review.pagination.showing', {
                from: showingFrom,
                to: showingTo,
                total: totalElements,
              })}
            </p>
            {totalPages > 1 && (
                <div className="flex items-center gap-2">
                  <button
                      type="button"
                      onClick={() => setPage((p) => Math.max(0, p - 1))}
                      disabled={currentPage === 0}
                      className="inline-flex items-center gap-1 rounded-control border border-border bg-card px-3 py-2 text-body-sm text-text-primary hover:bg-card-hover disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
                  >
                    <ChevronLeft size={16}/>
                    {t('review.pagination.prev')}
                  </button>
                  <span className="text-body-sm text-text-muted px-2">
                {t('review.pagination.page')} {currentPage + 1} {t('review.pagination.of')} {totalPages}
              </span>
                  <button
                      type="button"
                      onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
                      disabled={currentPage >= totalPages - 1}
                      className="inline-flex items-center gap-1 rounded-control border border-border bg-card px-3 py-2 text-body-sm text-text-primary hover:bg-card-hover disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
                  >
                    {t('review.pagination.next')}
                    <ChevronRight size={16}/>
                  </button>
                </div>
            )}
          </div>
      )}
    </div>
  );
}
