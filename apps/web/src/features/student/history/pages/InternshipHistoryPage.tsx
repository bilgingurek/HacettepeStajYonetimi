import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { History } from 'lucide-react';
import { getInternshipHistory, type InternshipHistoryItem, type InternshipStatus } from '../../../../services/studentHistory';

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

function formatDate(iso: string | null) {
  if (!iso) return '—';
  return new Date(iso).toLocaleDateString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  });
}

function formatRange(start: string | null, end: string | null) {
  if (!start && !end) return '—';
  return `${formatDate(start)} – ${formatDate(end)}`;
}

export function InternshipHistoryPage() {
  const { t } = useTranslation('dashboard');
  const navigate = useNavigate();

  const [items, setItems] = useState<InternshipHistoryItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    getInternshipHistory()
      .then(setItems)
      .catch((e) => setError(String(e?.message ?? 'serverError')))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="flex flex-col gap-section-gap">
      <div className="rounded-card border border-border bg-card shadow-card overflow-hidden">
        {loading && (
          <div className="px-6 py-12 text-center text-body text-text-muted">
            {t('history.loading')}
          </div>
        )}

        {!loading && error && (
          <div className="px-6 py-12 text-center text-body text-danger">
            {t('history.serverError')}
          </div>
        )}

        {!loading && !error && items.length === 0 && (
          <div className="px-6 py-12 text-center">
            <History size={32} className="mx-auto mb-3 text-text-muted" />
            <p className="text-body text-text-muted">{t('history.empty')}</p>
          </div>
        )}

        {!loading && !error && items.length > 0 && (
          <table className="w-full">
            <thead>
              <tr className="border-b border-border bg-surface">
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-28">
                  {t('history.tableCourse')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider">
                  {t('history.tableTitle')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-52">
                  {t('history.tableDates')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-28">
                  {t('history.tableWorkingDays')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-36">
                  {t('history.tableStatus')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-44">
                  {t('history.tableReviewer')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-36">
                  {t('history.tableReviewedAt')}
                </th>
                <th className="px-6 py-3 text-right text-caption text-text-muted font-semibold uppercase tracking-wider w-28">
                  {t('history.tableActions')}
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-border">
              {items.map((item) => (
                <tr
                  key={item.internshipId}
                  className="hover:bg-card-hover transition-colors duration-150"
                >
                  <td className="px-6 py-4">
                    <span className="rounded-badge bg-primary-subtle px-2.5 py-1 text-micro font-semibold text-primary">
                      {item.courseCode ?? '—'}
                    </span>
                  </td>
                  <td className="px-6 py-4">
                    <p className="text-body-sm font-semibold text-text-primary">
                      {item.title ?? '—'}
                    </p>
                    {item.reviewMessage && (
                      <p className="mt-0.5 text-caption text-text-muted line-clamp-1">
                        {item.reviewMessage}
                      </p>
                    )}
                  </td>
                  <td className="px-6 py-4 text-body-sm text-text-secondary">
                    {formatRange(item.startDate, item.endDate)}
                  </td>
                  <td className="px-6 py-4 text-body-sm text-text-secondary">
                    {item.workingDays ?? '—'}
                  </td>
                  <td className="px-6 py-4">
                    <span
                      className={[
                        'inline-flex items-center rounded-badge px-2.5 py-0.5 text-caption font-semibold',
                        STATUS_STYLES[item.status] ?? 'bg-surface text-text-muted',
                      ].join(' ')}
                    >
                      {t(`history.status.${item.status}`, item.status)}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-body-sm text-text-muted">
                    {item.reviewerEmail ?? '—'}
                  </td>
                  <td className="px-6 py-4 text-body-sm text-text-muted">
                    {formatDate(item.reviewedAt)}
                  </td>
                  <td className="px-6 py-4 text-right">
                    <button
                      type="button"
                      onClick={() => navigate(`/student/history/${item.internshipId}`)}
                      className="text-body-sm font-semibold text-primary hover:underline"
                    >
                      {t('history.actionView')}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
