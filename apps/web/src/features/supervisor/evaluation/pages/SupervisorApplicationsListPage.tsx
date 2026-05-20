import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { ClipboardCheck } from 'lucide-react';
import {
  listSupervisorApplications,
  type SupervisorApplicationSummary,
  type InternshipStatus,
} from '../../../../services/supervisorEvaluation';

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

function formatDate(iso: string) {
  return new Date(iso).toLocaleDateString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  });
}

export function SupervisorApplicationsListPage() {
  const { t } = useTranslation('dashboard');
  const navigate = useNavigate();

  const [applications, setApplications] = useState<SupervisorApplicationSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    listSupervisorApplications()
      .then(setApplications)
      .catch((e) => setError(String(e?.message ?? 'serverError')))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="flex flex-col gap-section-gap">
      <section className="flex items-center gap-3">
        <div className="flex h-10 w-10 items-center justify-center rounded-control bg-primary-subtle text-primary">
          <ClipboardCheck size={20} />
        </div>
        <div>
          <h1 className="text-h1 text-text-primary">{t('supervisorEval.pageTitle')}</h1>
          <p className="mt-0.5 text-body-sm text-text-secondary">{t('supervisorEval.subtitle')}</p>
        </div>
      </section>

      <div className="rounded-card border border-border bg-card shadow-card overflow-hidden">
        {loading && (
          <div className="px-6 py-12 text-center text-body text-text-muted">
            {t('supervisorEval.loading')}
          </div>
        )}

        {!loading && error && (
          <div className="px-6 py-12 text-center text-body text-danger">
            {t('supervisorEval.serverError')}
          </div>
        )}

        {!loading && !error && applications.length === 0 && (
          <div className="px-6 py-12 text-center">
            <ClipboardCheck size={32} className="mx-auto mb-3 text-text-muted" />
            <p className="text-body text-text-muted">{t('supervisorEval.empty')}</p>
          </div>
        )}

        {!loading && !error && applications.length > 0 && (
          <table className="w-full">
            <thead>
              <tr className="border-b border-border bg-surface">
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider">
                  {t('supervisorEval.tableStudentName')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-32">
                  {t('supervisorEval.tableStudentNumber')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-28">
                  {t('supervisorEval.tableCourse')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-36">
                  {t('supervisorEval.tableSubmitted')}
                </th>
                <th className="px-6 py-3 text-left text-caption text-text-muted font-semibold uppercase tracking-wider w-44">
                  {t('supervisorEval.tableStatus')}
                </th>
                <th className="px-6 py-3 text-right text-caption text-text-muted font-semibold uppercase tracking-wider w-32">
                  {t('supervisorEval.tableActions')}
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
                    <p className="text-body-sm font-semibold text-text-primary">{app.studentName}</p>
                    <p className="mt-0.5 text-caption text-text-muted">{app.studentEmail}</p>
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
                      {t(`supervisorEval.status.${app.status}`, app.status)}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-right">
                    <button
                      type="button"
                      onClick={() => navigate(`/supervisor/evaluations/${app.internshipId}`)}
                      className="text-body-sm font-semibold text-primary hover:underline"
                    >
                      {t('supervisorEval.actionEvaluate')}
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
